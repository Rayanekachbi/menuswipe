package fr.miage.menuswipe.importation.domain.analyse;

import fr.miage.menuswipe.catalogue.domain.Unite;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Décompose une ligne d'ingrédient brute en quantité, unité et nom (F4, étape 3 de l'algorithme).
 *
 * <p>Ordre de lecture : quantité (entier, décimal, fraction, fourchette dont on garde la borne basse),
 * puis unité de mesure (« g », « c. à soupe », « verre »…), sinon contenant (« gousse », « boîte »…),
 * compté à la pièce ou par son contenu chiffré (« 1 boîte de 400 g »), l'une ou l'autre éventuellement
 * précédée d'un adjectif de taille (« 1 bonne pincée »), puis le nom, coupé au premier complément
 * (« ( », « , », « ou », « pour », « avec », « en lamelles »…) ou au premier nombre qui le suit.
 * Sans quantité, la ligne vaut 1 pincée ; une quantité sans unité se compte à la pièce.
 */
public final class AnalyseurLigne {

    private static final int OPTIONS = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
    private static final int LONGUEUR_NOM_MAX = 100;

    private static final Map<Character, Double> FRACTIONS_UNICODE = Map.of(
            '½', 0.5, '¼', 0.25, '¾', 0.75, '⅓', 1.0 / 3, '⅔', 2.0 / 3, '⅛', 0.125);
    private static final String FRACTION_UNICODE = "[½¼¾⅓⅔⅛]";
    // « 1/2 », « 1,5 », « 1 ½ », « 1½ », « 1 1/2 », « ½ »
    private static final String NOMBRE = "(?:\\d+\\s*/\\s*\\d+|\\d+(?:[.,]\\d+)?(?:\\s*(?:" + FRACTION_UNICODE
            + "|\\d+\\s*/\\s*\\d+))?|" + FRACTION_UNICODE + ")";
    // une fourchette « 2 à 3 », « 2-3 », « 2 ou 3 » : on garde la borne basse
    private static final Pattern QUANTITE = Pattern.compile(
            "^(" + NOMBRE + ")(?:\\s*(?:à|a|-|–|ou)\\s*" + NOMBRE + ")?\\s*", OPTIONS);
    private static final Pattern UN_OU_UNE = Pattern.compile("^une?\\s+", OPTIONS);
    private static final Pattern QUELQUES = Pattern.compile("^quelques?\\s+", OPTIONS);

    // fin d'un mot d'unité, sans avaler l'apostrophe : « 2 l'... » n'est pas un litre
    private static final String FIN_DE_MOT = "(?=[\\s.,;:)]|$)";
    private static final String CUILLERE = "(?:c|cuil|cuill?[èe]res?|cuill?er[ée]es?)\\.?\\s*(?:à|a)\\.?\\s*";
    private static final List<Mesure> MESURES = List.of(
            new Mesure("(?:kg|kilos?|kilogrammes?)", Unite.G, 1000),
            new Mesure("(?:g|gr|grammes?)", Unite.G, 1),
            new Mesure("(?:ml|millilitres?)", Unite.ML, 1),
            new Mesure("(?:cl|centilitres?)", Unite.ML, 10),
            new Mesure("(?:dl|d[ée]cilitres?)", Unite.ML, 100),
            new Mesure("(?:l|litres?)", Unite.ML, 1000),
            new Mesure(CUILLERE + "(?:soupe|s\\.?)", Unite.CUILLERE_SOUPE, 1),
            new Mesure(CUILLERE + "(?:caf[ée]|c\\.?)", Unite.CUILLERE_CAFE, 1),
            new Mesure("(?:cs|càs|cas)", Unite.CUILLERE_SOUPE, 1),
            new Mesure("(?:cc|càc|cac)", Unite.CUILLERE_CAFE, 1),
            // « 2 cuillères d'huile », sans précision : une cuillère de table, donc à soupe
            new Mesure("(?:cuill?[èe]res?|cuill?er[ée]es?)", Unite.CUILLERE_SOUPE, 1),
            new Mesure("pinc[ée]es?", Unite.PINCEE, 1),
            // mesures usuelles de cuisine : un verre de 20 cl, une tasse de 25 cl, une bouteille de 75 cl
            new Mesure("verres?", Unite.ML, 200),
            new Mesure("tasses?", Unite.ML, 250),
            new Mesure("bouteilles?", Unite.ML, 750),
            // un filet d'huile vaut une cuillère à soupe ; un filet de poisson ou de bœuf reste un ingrédient
            new Mesure("filets?(?=\\s+(?:d'\\s*|de\\s+)(?:huile|vinaigre|cr[èe]me|jus|citron|sauce))",
                    Unite.CUILLERE_SOUPE, 1),
            // une noix de beurre fait 10 g, une noisette 5 g ; les noix et les noisettes restent des ingrédients
            new Mesure("noix(?=\\s+de\\s+beurre)", Unite.G, 10),
            new Mesure("noisettes?(?=\\s+de\\s+beurre)", Unite.G, 5));

    // contenants comptés à la pièce : « 2 gousses d'ail » donne 2 pièces d'ail
    private static final Pattern CONTENANT = Pattern.compile(
            "^(?:gousses?|tranches?|bo[îi]tes?|sachets?|pots?|brins?|bottes?|feuilles?|branches?|tiges?"
                    + "|poign[ée]es?|morceaux|morceau|cubes?|barquettes?|paquets?|briques?|bocal|bocaux"
                    + "|conserves?|boules?|rouleaux|rouleau|t[êe]tes?|b[âa]tons?|rondelles?)" + FIN_DE_MOT + "\\s*",
            OPTIONS);
    // « 1 bonne pincée », « 1 petite boîte » : un adjectif de taille peut précéder la mesure ou le contenant
    private static final Pattern TAILLE = Pattern.compile(
            "^(?:petite?s?|grande?s?|gros(?:se)?s?|bonne?s?|belles?|beaux?)\\s+", OPTIONS);
    // « bouquet garni » est un ingrédient : « bouquet » n'est un contenant que suivi de « de »
    private static final Pattern BOUQUET_DE = Pattern.compile("^bouquets?\\s+(?=de\\s|d')", OPTIONS);
    // contenu chiffré d'un contenant : « 1 boîte de 400 g de tomates » donne 400 g de tomates
    private static final Pattern DE = Pattern.compile("^(?:de\\s+|d')", OPTIONS);
    private static final Pattern ARTICLE = Pattern.compile("^(?:de\\s+la\\s+|de\\s+l'|de\\s+|d'|du\\s+|des\\s+)", OPTIONS);
    private static final Pattern MARQUE_PLURIEL = Pattern.compile("\\((?:s|x|es)\\)", OPTIONS);
    private static final List<String> COMPLEMENTS = List.of(
            "(", ",", ";", " ou ", " pour ", " d'environ", " environ", " soit ", " + ",
            " avec ", " dans ", " selon ", " au goût", " à votre goût", " bien ",
            " en lamelles", " en fines ", " en dés", " en rondelles", " en morceaux", " en tranches", " en cubes",
            " en julienne", " en quartiers", " en lanières");
    // « côte de bœuf 6 cm d'épaisseur » : un nombre après le nom ouvre un complément
    private static final Pattern NOMBRE_APRES_LE_NOM = Pattern.compile("\\s\\d");

    private AnalyseurLigne() {
    }

    /** Ligne décomposée ; vide si elle ne contient aucun nom d'ingrédient (« 2 », « - »). */
    public static Optional<LigneAnalysee> analyser(String ligneBrute) {
        Lecture mesuree = lireUnite(lireQuantite(nettoyer(ligneBrute)));
        String nom = nomDe(mesuree.reste());
        if (nom.isEmpty()) {
            return Optional.empty();
        }
        String nomAffiche = nomAffiche(nom);
        String cle = Normaliseur.normaliser(nomAffiche);
        if (cle.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new LigneAnalysee(ligneBrute, mesuree.quantite(), mesuree.unite(), nomAffiche, cle));
    }

    /** Ce qui a été compris de la ligne, et le texte qui reste à lire. Une quantité nulle signifie « absente ». */
    private record Lecture(double quantite, Unite unite, String reste) {
    }

    private static Lecture lireQuantite(String texte) {
        Matcher nombre = QUANTITE.matcher(texte);
        if (nombre.find()) {
            double valeur = valeur(nombre.group(1));
            if (valeur > 0) {
                return new Lecture(valeur, Unite.PIECE, texte.substring(nombre.end()));
            }
        }
        Matcher article = UN_OU_UNE.matcher(texte);
        if (article.find()) {
            return new Lecture(1, Unite.PIECE, texte.substring(article.end()));
        }
        return new Lecture(0, Unite.PINCEE, QUELQUES.matcher(texte).replaceFirst(""));
    }

    private static Lecture lireUnite(Lecture lue) {
        // sans nombre, « verre de vin » vaut un verre
        double nombre = lue.quantite() > 0 ? lue.quantite() : 1;
        Optional<Lecture> mesuree = lireMesureOuContenant(nombre, lue.reste());
        if (mesuree.isEmpty()) {
            Matcher taille = TAILLE.matcher(lue.reste());
            if (taille.find()) {
                mesuree = lireMesureOuContenant(nombre, lue.reste().substring(taille.end()));
            }
        }
        // sans unité : une quantité se compte à la pièce ; sans quantité, la ligne vaut 1 pincée
        return mesuree.orElseGet(() -> lue.quantite() > 0 ? lue : new Lecture(1, Unite.PINCEE, lue.reste()));
    }

    /** Mesure (« g », « c. à soupe », « verre »…) ou contenant (« boîte »…) écrit en tête du texte. */
    private static Optional<Lecture> lireMesureOuContenant(double nombre, String texte) {
        Optional<Lecture> mesuree = lireMesure(nombre, texte);
        if (mesuree.isPresent()) {
            return mesuree;
        }
        String sansContenant = retirerContenant(texte);
        if (sansContenant.equals(texte)) {
            return Optional.empty();
        }
        Optional<Lecture> contenu = lireContenu(nombre, sansContenant);
        if (contenu.isPresent()) {
            return contenu;
        }
        return nomDe(sansContenant).isEmpty()
                ? Optional.empty()
                : Optional.of(new Lecture(nombre, Unite.PIECE, sansContenant));
    }

    private static Optional<Lecture> lireMesure(double nombre, String texte) {
        for (Mesure mesure : MESURES) {
            Matcher unite = mesure.motif().matcher(texte);
            if (unite.find()) {
                return Optional.of(new Lecture(nombre * mesure.facteur(), mesure.unite(), texte.substring(unite.end())));
            }
        }
        return Optional.empty();
    }

    /** « de 400 g de tomates » après « 2 boîtes » : 2 × 400 g de tomates. */
    private static Optional<Lecture> lireContenu(double contenants, String texte) {
        Matcher de = DE.matcher(texte);
        if (!de.find()) {
            return Optional.empty();
        }
        Matcher nombre = QUANTITE.matcher(texte.substring(de.end()));
        if (!nombre.find()) {
            return Optional.empty();
        }
        double contenu = valeur(nombre.group(1));
        String reste = texte.substring(de.end() + nombre.end());
        return contenu > 0 ? lireMesure(contenants * contenu, reste) : Optional.empty();
    }

    private static String nettoyer(String ligne) {
        String uniformisee = ligne.replace('’', '\'').replace(' ', ' ').replace(' ', ' ');
        return MARQUE_PLURIEL.matcher(uniformisee).replaceAll("").replaceAll("\\s+", " ").strip();
    }

    private static String retirerContenant(String texte) {
        Matcher bouquet = BOUQUET_DE.matcher(texte);
        if (bouquet.find()) {
            return texte.substring(bouquet.end());
        }
        Matcher contenant = CONTENANT.matcher(texte);
        return contenant.find() ? texte.substring(contenant.end()) : texte;
    }

    /** Nom de l'ingrédient : sans article en tête, coupé au premier complément ou au premier nombre. */
    private static String nomDe(String texte) {
        String nom = ARTICLE.matcher(texte.strip()).replaceFirst("");
        String minuscules = nom.toLowerCase(Locale.ROOT);
        int coupure = nom.length();
        for (String complement : COMPLEMENTS) {
            int position = minuscules.indexOf(complement);
            if (position >= 0 && position < coupure) {
                coupure = position;
            }
        }
        Matcher nombre = NOMBRE_APRES_LE_NOM.matcher(nom);
        if (nombre.find() && nombre.start() < coupure) {
            coupure = nombre.start();
        }
        return nom.substring(0, coupure).strip();
    }

    /**
     * Nom lisible, utilisé si l'ingrédient est créé : sans qualificatif (« fraîches », « vierge »),
     * sans mot vide en tête ni en fin, avec une majuscule.
     */
    static String nomAffiche(String nom) {
        List<String> mots = Arrays.asList(nom.split(" "));
        List<String> sansQualificatif = new ArrayList<>(mots.stream().filter(m -> !Normaliseur.estQualificatif(m)).toList());
        retirerMotsVidesAuxBords(sansQualificatif);
        String affiche = String.join(" ", sansQualificatif.isEmpty() ? mots : sansQualificatif);
        affiche = affiche.substring(0, 1).toUpperCase(Locale.ROOT) + affiche.substring(1);
        return affiche.length() <= LONGUEUR_NOM_MAX ? affiche : affiche.substring(0, LONGUEUR_NOM_MAX).strip();
    }

    private static void retirerMotsVidesAuxBords(List<String> mots) {
        while (!mots.isEmpty() && Normaliseur.estMotVide(mots.get(0))) {
            mots.remove(0);
        }
        while (!mots.isEmpty() && Normaliseur.estMotVide(mots.get(mots.size() - 1))) {
            mots.remove(mots.size() - 1);
        }
    }

    /** Valeur d'un nombre écrit : « 1,5 », « 1/2 », « 1 ½ », « 1 1/2 » ; 0 pour une division par zéro. */
    static double valeur(String texte) {
        // espaces réduits d'abord, en temps linéaire : « \s*/\s* » pouvait revenir en arrière sur une longue suite d'espaces
        String nombre = texte.replace(',', '.').replaceAll("\\s+", " ").replace(" /", "/").replace("/ ", "/").strip();
        double total = 0;
        char dernier = nombre.charAt(nombre.length() - 1);
        if (FRACTIONS_UNICODE.containsKey(dernier)) {
            total += FRACTIONS_UNICODE.get(dernier);
            nombre = nombre.substring(0, nombre.length() - 1).strip();
        }
        if (nombre.contains("/")) {
            String[] parties = nombre.split(" ");
            String[] termes = parties[parties.length - 1].split("/");
            double denominateur = Double.parseDouble(termes[1]);
            if (denominateur == 0) {
                return 0;
            }
            total += Double.parseDouble(termes[0]) / denominateur;
            nombre = parties.length > 1 ? parties[0] : "";
        }
        if (!nombre.isEmpty()) {
            total += Double.parseDouble(nombre);
        }
        return total;
    }

    /** Unité de mesure écrite en tête du texte, avec son facteur vers l'unité du catalogue (kg → 1000 g). */
    private record Mesure(Pattern motif, Unite unite, double facteur) {

        Mesure(String expression, Unite unite, double facteur) {
            this(Pattern.compile("^" + expression + FIN_DE_MOT + "\\s*", OPTIONS), unite, facteur);
        }
    }
}
