package fr.miage.menuswipe.importation.adapter.out.site;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Règles d'un fichier robots.txt qui s'appliquent à notre robot (RFC 9309).
 *
 * <ul>
 *   <li>Le groupe qui nomme notre robot l'emporte ; sinon on suit le groupe {@code *} ; sans groupe, tout est permis.</li>
 *   <li>La règle dont le motif est le plus long gagne ; à longueur égale, {@code Allow} gagne.</li>
 *   <li>Un motif accepte {@code *} (n'importe quelle suite) et {@code $} final (fin du chemin).</li>
 * </ul>
 */
final class ReglesRobots {

    private static final ReglesRobots TOUT_AUTORISE = new ReglesRobots(List.of(), Optional.empty());
    private static final String CHEMIN_ROBOTS = "/robots.txt";

    private final List<Regle> regles;
    private final Optional<Duration> delai;

    private ReglesRobots(List<Regle> regles, Optional<Duration> delai) {
        this.regles = List.copyOf(regles);
        this.delai = delai;
    }

    /** RFC 9309, § 2.3.1.3 : un robots.txt absent (4xx) autorise tout. */
    static ReglesRobots toutAutorise() {
        return TOUT_AUTORISE;
    }

    /**
     * @param contenu texte du fichier robots.txt
     * @param produit nom de notre robot, celui qui débute l'en-tête User-Agent (« MenuSwipe »)
     */
    static ReglesRobots analyser(String contenu, String produit) {
        List<Groupe> groupes = lireGroupes(contenu);
        String jeton = produit.toLowerCase(Locale.ROOT);
        List<Groupe> applicables = groupes.stream().filter(groupe -> groupe.vise(jeton)).toList();
        if (applicables.isEmpty()) {
            applicables = groupes.stream().filter(groupe -> groupe.agents.contains("*")).toList();
        }
        List<Regle> regles = new ArrayList<>();
        Optional<Duration> delai = Optional.empty();
        for (Groupe groupe : applicables) {
            regles.addAll(groupe.regles);
            if (groupe.delai.isPresent() && (delai.isEmpty() || groupe.delai.get().compareTo(delai.get()) > 0)) {
                delai = groupe.delai;
            }
        }
        return new ReglesRobots(regles, delai);
    }

    /** @param chemin chemin de l'URL, requête comprise (« /recettes/x.aspx?page=2 ») */
    boolean autorise(String chemin) {
        if (CHEMIN_ROBOTS.equals(chemin)) {
            return true;
        }
        Regle retenue = null;
        for (Regle regle : regles) {
            if (regle.correspond(chemin) && (retenue == null || regle.plusSpecifiqueQue(retenue))) {
                retenue = regle;
            }
        }
        return retenue == null || retenue.autorise();
    }

    /** Délai entre deux requêtes demandé par le site (Crawl-delay, extension hors RFC). */
    Optional<Duration> delai() {
        return delai;
    }

    private static List<Groupe> lireGroupes(String contenu) {
        List<Groupe> groupes = new ArrayList<>();
        Groupe courant = null;
        boolean suiteDAgents = false;
        for (String brute : contenu.split("\\R")) {
            String ligne = sansCommentaire(brute);
            int deuxPoints = ligne.indexOf(':');
            if (deuxPoints < 0) {
                continue;
            }
            String cle = ligne.substring(0, deuxPoints).strip().toLowerCase(Locale.ROOT);
            String valeur = ligne.substring(deuxPoints + 1).strip();
            switch (cle) {
                case "user-agent" -> {
                    // des lignes User-agent consécutives partagent le même groupe de règles
                    if (courant == null || !suiteDAgents) {
                        courant = new Groupe();
                        groupes.add(courant);
                    }
                    suiteDAgents = true;
                    courant.agents.add(valeur.toLowerCase(Locale.ROOT));
                }
                case "allow", "disallow" -> {
                    suiteDAgents = false;
                    // « Disallow: » vide ne restreint rien
                    if (courant != null && !valeur.isEmpty()) {
                        courant.regles.add(Regle.de("allow".equals(cle), valeur));
                    }
                }
                case "crawl-delay" -> {
                    suiteDAgents = false;
                    if (courant != null) {
                        courant.delai = secondes(valeur);
                    }
                }
                default -> {
                    // Sitemap et extensions inconnues : hors groupe, ignorées
                }
            }
        }
        return groupes;
    }

    private static String sansCommentaire(String ligne) {
        int diese = ligne.indexOf('#');
        return (diese < 0 ? ligne : ligne.substring(0, diese)).strip();
    }

    private static Optional<Duration> secondes(String valeur) {
        try {
            double secondes = Double.parseDouble(valeur);
            return secondes > 0 && Double.isFinite(secondes)
                    ? Optional.of(Duration.ofMillis(Math.round(secondes * 1000)))
                    : Optional.empty();
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private static final class Groupe {

        private final List<String> agents = new ArrayList<>();
        private final List<Regle> regles = new ArrayList<>();
        private Optional<Duration> delai = Optional.empty();

        /** « MenuSwipe » et « menuswipe* » nous visent ; « * » seul est traité à part. */
        boolean vise(String jeton) {
            return agents.stream().anyMatch(agent -> agent.equals(jeton)
                    || agent.length() > 1 && agent.endsWith("*")
                    && jeton.startsWith(agent.substring(0, agent.length() - 1)));
        }
    }

    private record Regle(boolean autorise, String motif, Pattern expression) {

        static Regle de(boolean autorise, String motif) {
            boolean finAncree = motif.endsWith("$");
            String corps = finAncree ? motif.substring(0, motif.length() - 1) : motif;
            String expression = Arrays.stream(corps.split("\\*", -1))
                    .map(Pattern::quote)
                    .collect(Collectors.joining(".*"));
            return new Regle(autorise, motif, Pattern.compile(expression + (finAncree ? "$" : "")));
        }

        /** Un motif s'applique depuis le début du chemin. */
        boolean correspond(String chemin) {
            return expression.matcher(chemin).lookingAt();
        }

        boolean plusSpecifiqueQue(Regle autre) {
            return motif.length() > autre.motif.length()
                    || motif.length() == autre.motif.length() && autorise && !autre.autorise;
        }
    }
}
