package fr.miage.menuswipe.importation.adapter.out.site;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sun.net.httpserver.HttpServer;
import fr.miage.menuswipe.importation.domain.PageIndisponibleException;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Le lecteur face à un vrai serveur HTTP local : aucun accès à Internet. */
class LecteurPageHttpTest {

    private static final String AGENT = "MenuSwipe-test/1.0 (tests)";

    private final List<Requete> requetes = new CopyOnWriteArrayList<>();
    private final Map<String, Reponse> reponses = new ConcurrentHashMap<>();
    private HttpServer serveur;
    private String base;

    private record Requete(String chemin, String agent, long instantNanos) {
    }

    private record Reponse(int statut, byte[] corps, String typeContenu) {

        static Reponse html(int statut, String corps) {
            return new Reponse(statut, corps.getBytes(StandardCharsets.UTF_8), "text/html; charset=utf-8");
        }
    }

    @BeforeEach
    void demarrerServeur() throws IOException {
        serveur = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        serveur.createContext("/", echange -> {
            requetes.add(new Requete(echange.getRequestURI().toString(),
                    echange.getRequestHeaders().getFirst("User-Agent"), System.nanoTime()));
            Reponse reponse = reponses.getOrDefault(echange.getRequestURI().getPath(), Reponse.html(404, ""));
            echange.getResponseHeaders().set("Content-Type", reponse.typeContenu());
            echange.sendResponseHeaders(reponse.statut(), reponse.corps().length == 0 ? -1 : reponse.corps().length);
            try (OutputStream sortie = echange.getResponseBody()) {
                sortie.write(reponse.corps());
            }
        });
        serveur.start();
        base = "http://127.0.0.1:" + serveur.getAddress().getPort();
    }

    @AfterEach
    void arreterServeur() {
        serveur.stop(0);
    }

    private LecteurPageHttp lecteur(Duration pause) {
        return new LecteurPageHttp(AGENT, pause, Duration.ofSeconds(5), Clock.systemUTC());
    }

    @Test
    void litUnePageEnSIdentifiantEtLitLeRobotsTxtUneSeuleFois() {
        reponses.put("/recette-1", Reponse.html(200, "<html>poulet</html>"));
        reponses.put("/recette-2", Reponse.html(200, "<html>soupe</html>"));
        LecteurPageHttp lecteur = lecteur(Duration.ZERO);

        assertThat(lecteur.lire(base + "/recette-1")).isEqualTo("<html>poulet</html>");
        assertThat(lecteur.lire(base + "/recette-2")).isEqualTo("<html>soupe</html>");

        assertThat(requetes).extracting(Requete::chemin).containsExactly("/robots.txt", "/recette-1", "/recette-2");
        assertThat(requetes).extracting(Requete::agent).containsOnly(AGENT);
    }

    @Test
    void uneRegleDuRobotsTxtEmpecheDeLireLaPage() {
        reponses.put("/robots.txt", Reponse.html(200, "User-agent: *\nDisallow: /prive/\n"));
        reponses.put("/prive/recette", Reponse.html(200, "secret"));

        assertThatThrownBy(() -> lecteur(Duration.ZERO).lire(base + "/prive/recette"))
                .isInstanceOf(PageIndisponibleException.class)
                .hasMessageContaining("robots.txt");
        assertThat(requetes).extracting(Requete::chemin).containsExactly("/robots.txt");
    }

    @Test
    void unRobotsTxtEnErreurServeurInterditToutEtEstRedemandeEnsuite() {
        reponses.put("/robots.txt", Reponse.html(503, "maintenance"));
        reponses.put("/recette", Reponse.html(200, "ok"));
        LecteurPageHttp lecteur = lecteur(Duration.ZERO);

        assertThatThrownBy(() -> lecteur.lire(base + "/recette")).isInstanceOf(PageIndisponibleException.class);
        reponses.put("/robots.txt", Reponse.html(404, ""));

        assertThat(lecteur.lire(base + "/recette")).isEqualTo("ok");
        assertThat(requetes).extracting(Requete::chemin).containsExactly("/robots.txt", "/robots.txt", "/recette");
    }

    @Test
    void uneReponseAutreQue200EstUnePageIndisponible() {
        assertThatThrownBy(() -> lecteur(Duration.ZERO).lire(base + "/absente"))
                .isInstanceOf(PageIndisponibleException.class)
                .hasMessageContaining("HTTP 404");
    }

    @Test
    void laisseUnePauseEntreDeuxRequetesAuMemeSite() {
        Duration pause = Duration.ofMillis(200);
        reponses.put("/recette", Reponse.html(200, "ok"));
        LecteurPageHttp lecteur = lecteur(pause);

        lecteur.lire(base + "/recette");
        lecteur.lire(base + "/recette");

        for (int i = 1; i < requetes.size(); i++) {
            long ecartNanos = requetes.get(i).instantNanos() - requetes.get(i - 1).instantNanos();
            assertThat(Duration.ofNanos(ecartNanos)).isGreaterThanOrEqualTo(pause);
        }
    }

    @Test
    void respecteLEncodageDeclareParLeSite() {
        reponses.put("/latin", new Reponse(200, "crème brûlée".getBytes(StandardCharsets.ISO_8859_1),
                "text/html; charset=ISO-8859-1"));

        assertThat(lecteur(Duration.ZERO).lire(base + "/latin")).isEqualTo("crème brûlée");
    }

    @Test
    void refuseUnePageTropVolumineuse() {
        reponses.put("/enorme", new Reponse(200, new byte[LecteurPageHttp.TAILLE_MAX_OCTETS + 1], "text/html"));

        assertThatThrownBy(() -> lecteur(Duration.ZERO).lire(base + "/enorme"))
                .isInstanceOf(PageIndisponibleException.class)
                .hasMessageContaining("octets");
    }

    @Test
    void refuseUneAdresseQuiNEstPasHttp() {
        LecteurPageHttp lecteur = lecteur(Duration.ZERO);

        assertThatThrownBy(() -> lecteur.lire("ftp://example.org/recette")).isInstanceOf(PageIndisponibleException.class);
        assertThatThrownBy(() -> lecteur.lire("pas une adresse")).isInstanceOf(PageIndisponibleException.class);
        assertThat(requetes).isEmpty();
    }
}
