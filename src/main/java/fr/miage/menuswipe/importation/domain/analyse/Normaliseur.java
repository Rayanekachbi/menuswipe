package fr.miage.menuswipe.importation.domain.analyse;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Clé de comparaison d'un nom d'ingrédient ou de recette (F4, étape 4 de l'algorithme).
 *
 * <p>« Huile d'olive vierge » et « huile d'olive » donnent la même clé, « huile olive » :
 * minuscules, sans accents ni ponctuation, sans mots vides ni qualificatifs d'une liste fermée,
 * chaque mot au singulier (dernier {@code s} ou {@code x} retiré).
 */
public final class Normaliseur {

    private static final Set<String> MOTS_VIDES = Set.of(
            "de", "d", "du", "des", "la", "le", "les", "l", "a", "au", "aux", "en", "et", "un", "une",
            "pour", "avec");

    /** Qualificatifs qui ne changent pas l'ingrédient. Les couleurs sont gardées : un oignon rouge n'est pas un oignon. */
    private static final Set<String> QUALIFICATIFS = Set.of(
            "frais", "fraiche", "fraiches",
            "hache", "haches", "hachee", "hachees",
            "emince", "eminces", "emincee", "emincees",
            "coupe", "coupes", "coupee", "coupees",
            "rape", "rapes", "rapee", "rapees",
            "surgele", "surgeles", "surgelee", "surgelees",
            "gros", "grosse", "grosses",
            "petit", "petits", "petite", "petites",
            "moyen", "moyens", "moyenne", "moyennes",
            "bio", "entier", "entiers", "entiere", "entieres",
            "vierge", "extra",
            "fin", "fins", "fine", "fines",
            "environ", "mur", "murs", "mure", "mures", "rotir",
            "rase", "rases", "bombee", "bombees",
            // ajoutés après le premier import réel : « Ail écrasées », « Crevettes décortiquées »…
            "ecrase", "ecrases", "ecrasee", "ecrasees",
            "egoutte", "egouttes", "egouttee", "egouttees",
            "decortique", "decortiques", "decortiquee", "decortiquees",
            "epluche", "epluches", "epluchee", "epluchees",
            "cisele", "ciseles", "ciselee", "ciselees",
            "dilue", "dilues", "diluee", "diluees",
            "pique", "piques", "piquee", "piquees",
            "fermier", "fermiers", "fermiere", "fermieres",
            // « sec » et « séché » (même forme sans accent) ; les tomates séchées (« sechees ») restent distinctes
            "sec", "secs", "seche",
            "aop", "aoc", "igp");

    /** « riz », « jus » : en dessous de 4 lettres, le s ou le x final fait partie du mot. */
    private static final int LONGUEUR_MIN_PLURIEL = 4;

    private static final Pattern DIACRITIQUES = Pattern.compile("\\p{M}+");
    private static final Pattern SEPARATEURS = Pattern.compile("[^a-z0-9]+");
    // « Champignon(s) » : la marque de pluriel n'est pas un mot
    private static final Pattern MARQUE_PLURIEL = Pattern.compile("\\((?:s|x|es)\\)");

    private Normaliseur() {
    }

    /** Clé du nom ; vide si le nom ne contient que des mots vides ou de la ponctuation. */
    public static String normaliser(String nom) {
        List<String> utiles = mots(nom).stream().filter(mot -> !MOTS_VIDES.contains(mot)).toList();
        List<String> sansQualificatif = utiles.stream().filter(mot -> !QUALIFICATIFS.contains(mot)).toList();
        // « mûres » ou « fines herbes » : on garde les qualificatifs plutôt que de vider le nom
        List<String> retenus = sansQualificatif.isEmpty() ? utiles : sansQualificatif;
        return retenus.stream().map(Normaliseur::singulier).collect(Collectors.joining(" "));
    }

    /** Minuscules, sans accents ni ponctuation, sans rien retirer : « Bœuf haché » devient « boeuf hache ». */
    public static String simplifier(String texte) {
        return String.join(" ", mots(texte));
    }

    /** Vrai si le mot, une fois normalisé, appartient à la liste fermée des qualificatifs. */
    public static boolean estQualificatif(String mot) {
        List<String> parties = mots(mot);
        return !parties.isEmpty() && QUALIFICATIFS.containsAll(parties);
    }

    /** Vrai si le mot, une fois normalisé, n'est fait que de mots vides (« de », « d' », « à »…). */
    public static boolean estMotVide(String mot) {
        List<String> parties = mots(mot);
        return !parties.isEmpty() && MOTS_VIDES.containsAll(parties);
    }

    /** Minuscules, sans accents (œ devient oe), découpé sur tout ce qui n'est ni lettre ni chiffre. */
    static List<String> mots(String texte) {
        String minuscules = texte.toLowerCase(Locale.ROOT).replace("œ", "oe").replace("æ", "ae");
        String sansPluriel = MARQUE_PLURIEL.matcher(minuscules).replaceAll("");
        String sansAccents = DIACRITIQUES.matcher(Normalizer.normalize(sansPluriel, Normalizer.Form.NFD)).replaceAll("");
        return Arrays.stream(SEPARATEURS.split(sansAccents)).filter(mot -> !mot.isEmpty()).toList();
    }

    static String singulier(String mot) {
        boolean pluriel = mot.endsWith("s") || mot.endsWith("x");
        return pluriel && mot.length() >= LONGUEUR_MIN_PLURIEL ? mot.substring(0, mot.length() - 1) : mot;
    }
}
