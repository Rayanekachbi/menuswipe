package fr.miage.menuswipe.importation.domain;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Décide si les données d'une page font une recette exploitable, et lit son rendement et sa durée.
 *
 * <p>Règles de rejet : pas de nom, pas de portions lisibles (ou plus de {@value #PORTIONS_MAX},
 * signe d'un rendement en grammes ou en pièces), ou aucune ligne d'ingrédient. Une photo illisible ne rejette
 * pas la recette : elle est simplement ignorée.
 */
public final class LectureRecette {

    public static final int PORTIONS_MAX = 50;
    public static final int LONGUEUR_NOM_MAX = 200;
    /** Longueur de la colonne photo_url : une adresse plus longue est ignorée plutôt que refusée par la base. */
    public static final int LONGUEUR_PHOTO_MAX = 500;

    private static final Pattern PREMIER_ENTIER = Pattern.compile("\\d+");
    // suffixe destiné aux moteurs de recherche : « Lasagnes : la meilleure recette »
    private static final Pattern SUFFIXE_RECETTE = Pattern.compile(
            "\\s*:[^:]*\\brecettes?\\b.*$", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    // durée ISO 8601 de schema.org : PT1H15M, PT45M, P0DT1H...
    private static final Pattern DUREE_ISO = Pattern.compile(
            "P(?:(\\d+)D)?(?:T(?:(\\d+)H)?(?:(\\d+)M)?(?:\\d+(?:\\.\\d+)?S)?)?", Pattern.CASE_INSENSITIVE);
    private static final int MINUTES_PAR_HEURE = 60;
    private static final int MINUTES_PAR_JOUR = 24 * MINUTES_PAR_HEURE;

    private LectureRecette() {
    }

    public static RecetteExtraite lire(String url, DonneesRecette donnees) {
        String nom = donnees.nom().map(LectureRecette::sansSuffixe).filter(n -> !n.isEmpty())
                .orElseThrow(() -> new RecetteRejeteeException("recette sans nom"));
        int portions = donnees.rendement().flatMap(LectureRecette::premierEntier)
                .filter(p -> p >= 1 && p <= PORTIONS_MAX)
                .orElseThrow(() -> new RecetteRejeteeException("portions illisibles : " + donnees.rendement().orElse("absentes")));
        List<String> lignes = donnees.ingredients().stream().map(String::strip).filter(l -> !l.isEmpty()).toList();
        if (lignes.isEmpty()) {
            throw new RecetteRejeteeException("recette sans ingrédient");
        }
        return new RecetteExtraite(tronquer(nom), url, portions, lignes, duree(donnees), photo(url, donnees));
    }

    /**
     * Adresse de la photo, résolue par rapport à la page (« /img/poulet.jpg ») ; vide si elle n'est pas une
     * adresse http(s) ou dépasse {@value #LONGUEUR_PHOTO_MAX} caractères.
     */
    static Optional<String> photo(String url, DonneesRecette donnees) {
        return donnees.image().flatMap(image -> adresseWeb(url, image))
                .filter(adresse -> adresse.length() <= LONGUEUR_PHOTO_MAX);
    }

    private static Optional<String> adresseWeb(String page, String image) {
        try {
            URI adresse = new URI(page).resolve(new URI(image.strip()));
            String schema = adresse.getScheme() == null ? "" : adresse.getScheme().toLowerCase(Locale.ROOT);
            boolean web = (schema.equals("http") || schema.equals("https")) && adresse.getHost() != null;
            return web ? Optional.of(adresse.toString()) : Optional.empty();
        } catch (URISyntaxException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    /**
     * Nom sans le suffixe que certains sites ajoutent pour les moteurs de recherche : on coupe au premier
     * « : » suivi d'un segment qui contient « recette ». « Tartiflette : la vraie recette : la meilleure
     * recette » devient « Tartiflette ». Un nom réduit à ce suffixe est gardé tel quel.
     */
    static String sansSuffixe(String nom) {
        String complet = nom.strip();
        String court = SUFFIXE_RECETTE.matcher(complet).replaceFirst("").strip();
        return court.isEmpty() ? complet : court;
    }

    /** Durée totale ; à défaut, préparation + cuisson. */
    static OptionalInt duree(DonneesRecette donnees) {
        OptionalInt totale = donnees.dureeTotale().map(LectureRecette::minutes).orElse(OptionalInt.empty());
        if (totale.isPresent()) {
            return totale;
        }
        int somme = donnees.dureePreparation().map(LectureRecette::minutes).orElse(OptionalInt.empty()).orElse(0)
                + donnees.dureeCuisson().map(LectureRecette::minutes).orElse(OptionalInt.empty()).orElse(0);
        return somme > 0 ? OptionalInt.of(somme) : OptionalInt.empty();
    }

    /** Minutes d'une durée ISO 8601 ; vide si elle est illisible ou nulle. Les secondes sont ignorées. */
    static OptionalInt minutes(String dureeIso) {
        Matcher m = DUREE_ISO.matcher(dureeIso.strip());
        if (!m.matches()) {
            return OptionalInt.empty();
        }
        long total = entier(m.group(1)) * MINUTES_PAR_JOUR + entier(m.group(2)) * MINUTES_PAR_HEURE + entier(m.group(3));
        return total > 0 && total <= Integer.MAX_VALUE ? OptionalInt.of((int) total) : OptionalInt.empty();
    }

    /** « 4 personnes », « Pour 6 à 8 parts », « 4 » : le premier entier. */
    static Optional<Integer> premierEntier(String rendement) {
        Matcher m = PREMIER_ENTIER.matcher(rendement);
        if (!m.find()) {
            return Optional.empty();
        }
        try {
            return Optional.of(Integer.parseInt(m.group()));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private static long entier(String groupe) {
        return groupe == null ? 0 : Long.parseLong(groupe);
    }

    private static String tronquer(String nom) {
        return nom.length() <= LONGUEUR_NOM_MAX ? nom : nom.substring(0, LONGUEUR_NOM_MAX).strip();
    }
}
