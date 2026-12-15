package fr.miage.menuswipe.importation.adapter.out.site;

import fr.miage.menuswipe.importation.application.port.out.LecteurPage;
import fr.miage.menuswipe.importation.domain.PageIndisponibleException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Téléchargement poli d'une page : le robot s'identifie, respecte le robots.txt de chaque site
 * (RFC 9309) et laisse une pause entre deux requêtes au même site.
 */
public final class LecteurPageHttp implements LecteurPage {

    /** Une page de recette pèse quelques centaines de ko : au-delà, ce n'est pas une page de recette. */
    static final int TAILLE_MAX_OCTETS = 5 * 1024 * 1024;
    /** RFC 9309, § 2.4 : un robots.txt ne doit pas servir plus de 24 heures sans être relu. */
    private static final Duration VALIDITE_ROBOTS = Duration.ofHours(24);
    /** Un Crawl-delay démesuré bloquerait l'import : au-delà, on s'en tient à ce plafond. */
    private static final Duration DELAI_ROBOTS_MAX = Duration.ofSeconds(30);
    private static final Pattern CHARSET = Pattern.compile("(?i)charset\\s*=\\s*\"?([\\w.:-]+)");

    private final HttpClient client;
    private final String agent;
    private final String produit;
    private final Duration pause;
    private final Duration delaiReponse;
    private final Clock horloge;
    private final Map<String, RobotsEnCache> robots = new ConcurrentHashMap<>();
    private final Map<String, Instant> prochaineRequete = new ConcurrentHashMap<>();

    /**
     * @param agent        en-tête User-Agent ; son premier mot est le nom du robot cherché dans les robots.txt
     * @param pause        pause minimale entre deux requêtes au même site
     * @param delaiReponse délai maximal de connexion, puis de réponse
     */
    public LecteurPageHttp(String agent, Duration pause, Duration delaiReponse, Clock horloge) {
        this.agent = Objects.requireNonNull(agent);
        this.produit = agent.split("[/\\s]", 2)[0];
        this.pause = Objects.requireNonNull(pause);
        this.delaiReponse = Objects.requireNonNull(delaiReponse);
        this.horloge = Objects.requireNonNull(horloge);
        this.client = HttpClient.newBuilder()
                .connectTimeout(delaiReponse)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    @Override
    public String lire(String url) {
        URI uri = verifier(url);
        String origine = origine(uri);
        if (!regles(origine).autorise(cheminEtRequete(uri))) {
            throw new PageIndisponibleException("refusée par le robots.txt du site : " + url);
        }
        Reponse reponse = envoyer(uri, origine);
        if (reponse.statut() != 200) {
            throw new PageIndisponibleException("HTTP " + reponse.statut() + " pour " + url);
        }
        return reponse.corps();
    }

    private ReglesRobots regles(String origine) {
        RobotsEnCache enCache = robots.get(origine);
        if (enCache != null && horloge.instant().isBefore(enCache.valableJusqua())) {
            return enCache.regles();
        }
        ReglesRobots regles = telechargerRobots(origine);
        robots.put(origine, new RobotsEnCache(regles, horloge.instant().plus(VALIDITE_ROBOTS)));
        return regles;
    }

    /** Les erreurs serveur et réseau ne sont pas mises en cache : on retentera au prochain import. */
    private ReglesRobots telechargerRobots(String origine) {
        Reponse reponse = envoyer(URI.create(origine + "/robots.txt"), origine);
        if (reponse.statut() >= 200 && reponse.statut() < 300) {
            return ReglesRobots.analyser(reponse.corps(), produit);
        }
        if (reponse.statut() >= 400 && reponse.statut() < 500) {
            return ReglesRobots.toutAutorise();
        }
        // RFC 9309, § 2.3.1.4 : robots.txt injoignable, le site entier est considéré comme interdit
        throw new PageIndisponibleException("robots.txt injoignable (HTTP " + reponse.statut() + ") pour " + origine);
    }

    private Reponse envoyer(URI uri, String origine) {
        HttpRequest requete = HttpRequest.newBuilder(uri)
                .timeout(delaiReponse)
                .header("User-Agent", agent)
                .header("Accept", "text/html,application/xhtml+xml,text/plain;q=0.9,*/*;q=0.5")
                .header("Accept-Language", "fr-FR,fr;q=0.9")
                .GET()
                .build();
        try {
            attendreSonTour(origine);
            HttpResponse<InputStream> reponse = client.send(requete, HttpResponse.BodyHandlers.ofInputStream());
            try (InputStream corps = reponse.body()) {
                byte[] octets = corps.readNBytes(TAILLE_MAX_OCTETS + 1);
                if (octets.length > TAILLE_MAX_OCTETS) {
                    throw new PageIndisponibleException("page de plus de " + TAILLE_MAX_OCTETS + " octets : " + uri);
                }
                return new Reponse(reponse.statusCode(), new String(octets, encodage(reponse)));
            }
        } catch (IOException e) {
            throw new PageIndisponibleException("lecture impossible de " + uri + " : " + e.getMessage());
        } catch (InterruptedException e) {
            // l'application s'arrête : le service d'import voit le drapeau et s'arrête à son tour
            Thread.currentThread().interrupt();
            throw new PageIndisponibleException("lecture interrompue : " + uri);
        } finally {
            prochaineRequete.put(origine, horloge.instant().plus(pauseApres(origine)));
        }
    }

    private void attendreSonTour(String origine) throws InterruptedException {
        Instant prochaine = prochaineRequete.get(origine);
        if (prochaine != null) {
            Duration attente = Duration.between(horloge.instant(), prochaine);
            if (attente.isPositive()) {
                Thread.sleep(attente);
            }
        }
    }

    private Duration pauseApres(String origine) {
        RobotsEnCache enCache = robots.get(origine);
        Duration demande = enCache == null ? Duration.ZERO : enCache.regles().delai()
                .map(delai -> delai.compareTo(DELAI_ROBOTS_MAX) > 0 ? DELAI_ROBOTS_MAX : delai)
                .orElse(Duration.ZERO);
        return demande.compareTo(pause) > 0 ? demande : pause;
    }

    private static URI verifier(String url) {
        try {
            URI uri = new URI(url);
            if (!("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                    || uri.getHost() == null) {
                throw new PageIndisponibleException("URL non prise en charge : " + url);
            }
            return uri;
        } catch (URISyntaxException e) {
            throw new PageIndisponibleException("URL invalide : " + url);
        }
    }

    private static String origine(URI uri) {
        String port = uri.getPort() < 0 ? "" : ":" + uri.getPort();
        return uri.getScheme().toLowerCase(Locale.ROOT) + "://" + uri.getHost().toLowerCase(Locale.ROOT) + port;
    }

    private static String cheminEtRequete(URI uri) {
        String chemin = uri.getRawPath() == null || uri.getRawPath().isEmpty() ? "/" : uri.getRawPath();
        return uri.getRawQuery() == null ? chemin : chemin + "?" + uri.getRawQuery();
    }

    /** Les trois sites servent de l'UTF-8 ; un autre encodage déclaré est respecté. */
    private static Charset encodage(HttpResponse<?> reponse) {
        return reponse.headers().firstValue("Content-Type")
                .flatMap(LecteurPageHttp::encodageDeclare)
                .orElse(StandardCharsets.UTF_8);
    }

    private static Optional<Charset> encodageDeclare(String typeContenu) {
        Matcher declare = CHARSET.matcher(typeContenu);
        if (!declare.find()) {
            return Optional.empty();
        }
        try {
            return Optional.of(Charset.forName(declare.group(1)));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    private record Reponse(int statut, String corps) {
    }

    private record RobotsEnCache(ReglesRobots regles, Instant valableJusqua) {
    }
}
