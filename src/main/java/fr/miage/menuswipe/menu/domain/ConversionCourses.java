package fr.miage.menuswipe.menu.domain;

import fr.miage.menuswipe.catalogue.domain.Ingredient;
import fr.miage.menuswipe.catalogue.domain.Unite;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Une liste de courses ne compte pas en cuillères : « 100 c. à café de sucre » ne se lit pas dans un magasin.
 *
 * <p>Règle : une quantité en cuillères ou en pincées qui atteint {@value #SEUIL_METRIQUE} g, soit
 * {@value #CUILLERES_A_CAFE_MAX} cuillères à café, est convertie en millilitres pour un liquide et en grammes sinon
 * (1 c. à soupe = 15, 1 c. à café = 5, 1 pincée = 0,5 ; on confond 1 ml et 1 g). En dessous, la mesure de cuisine
 * reste plus parlante. Un ingrédient vendu en paquets garde son unité, celle de la taille du paquet.
 *
 * <p>On convertit la quantité déjà arrondie à l'entier supérieur : elle surestime au plus d'une cuillère.
 */
public final class ConversionCourses {

    static final int CUILLERES_A_CAFE_MAX = 5;
    static final double SEUIL_METRIQUE = 25;

    private static final Map<Unite, Double> CONTENANCE = Map.of(
            Unite.CUILLERE_SOUPE, 15.0, Unite.CUILLERE_CAFE, 5.0, Unite.PINCEE, 0.5);
    // liste fermée : ce qui s'achète au volume ; le reste (sucre, farine, épices, moutarde, miel…) au poids
    private static final Pattern LIQUIDE = Pattern.compile("\\b(?:huiles?|vinaigres?|vinaigrettes?|lait|cremes?|vins?"
            + "|eaux?|jus|sauces?|sirops?|bouillons?|fumets?|alcools?|rhums?|cognac|porto|bieres?|cidres?|liqueurs?"
            + "|whisky|calvados|armagnac|kirsch|madere|marsala|vodka|champagne|pastis|sake|mirin|nuoc|tabasco"
            + "|extraits?)\\b");

    private ConversionCourses() {
    }

    /** La quantité à lire dans la liste pour {@code quantite} de l'ingrédient, comptée dans son unité. */
    public static QuantiteLisible lisible(Ingredient ingredient, long quantite) {
        Double contenance = CONTENANCE.get(ingredient.unite());
        if (contenance == null || ingredient.taillePaquet().isPresent() || quantite * contenance < SEUIL_METRIQUE) {
            return new QuantiteLisible(quantite, ingredient.unite());
        }
        Unite metrique = estLiquide(ingredient.nom()) ? Unite.ML : Unite.G;
        return new QuantiteLisible((long) Math.ceil(quantite * contenance), metrique);
    }

    static boolean estLiquide(String nom) {
        String sansAccents = Normalizer.normalize(nom, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return LIQUIDE.matcher(sansAccents.toLowerCase(Locale.ROOT)).find();
    }
}
