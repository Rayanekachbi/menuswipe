package fr.miage.menuswipe.importation.domain.analyse;

import fr.miage.menuswipe.catalogue.domain.Unite;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Équivalences entre unités, pour exprimer une ligne dans l'unité de l'ingrédient du catalogue.
 *
 * <p>Équivalences exactes : 1 c. à soupe = 3 c. à café = 15 g ou 15 ml ; 1 c. à café = 5 g ou 5 ml ;
 * 1 pincée = 0,5 g.
 *
 * <p>Équivalences approchées, pour toutes les autres paires : sans elles, une recette réelle donnait des
 * quantités absurdes (« 1 kg d'oignon » compté 1000 pièces). 1 ml ≈ 1 g, la densité de l'eau ;
 * 1 pièce ≈ 100 g ; la pièce et la pincée se comptent toutes les deux, on garde donc le nombre
 * (« 2 branches de thym » font 2 pincées). Ces équivalences ne sont pas transitives :
 * 1 pièce vaut 1 pincée, mais 100 g, soit 200 pincées.
 */
public final class ConversionUnites {

    /** Poids retenu pour une pièce : l'ordre de grandeur d'un légume ou d'un fruit courant. */
    static final double GRAMMES_PAR_PIECE = 100;

    private static final Map<Unite, Double> EN_GRAMMES = Map.of(
            Unite.G, 1.0, Unite.CUILLERE_SOUPE, 15.0, Unite.CUILLERE_CAFE, 5.0, Unite.PINCEE, 0.5);
    private static final Map<Unite, Double> EN_MILLILITRES = Map.of(
            Unite.ML, 1.0, Unite.CUILLERE_SOUPE, 15.0, Unite.CUILLERE_CAFE, 5.0);
    private static final List<Map<Unite, Double>> FAMILLES = List.of(EN_GRAMMES, EN_MILLILITRES);
    /** Unités qui se comptent plutôt qu'elles ne se mesurent. */
    private static final Set<Unite> DENOMBRABLES = EnumSet.of(Unite.PIECE, Unite.PINCEE);
    /** Équivalent approché de chaque unité en grammes, avec 1 ml ≈ 1 g et 1 pièce ≈ 100 g. */
    private static final Map<Unite, Double> GRAMMES_APPROCHES = Map.of(
            Unite.G, 1.0, Unite.ML, 1.0, Unite.CUILLERE_SOUPE, 15.0, Unite.CUILLERE_CAFE, 5.0,
            Unite.PINCEE, 0.5, Unite.PIECE, GRAMMES_PAR_PIECE);
    /** Une quantité à peine au-dessus d'un entier (erreur d'arrondi) ne doit pas passer à l'entier suivant. */
    private static final double TOLERANCE = 1e-9;

    private ConversionUnites() {
    }

    /**
     * Quantité exprimée dans l'unité cible.
     *
     * @param approchee vrai si la conversion repose sur une équivalence approchée, à vérifier
     */
    public record Conversion(double quantite, boolean approchee) {
    }

    /** Toute paire d'unités a une équivalence : exacte si elle existe, approchée sinon. */
    public static Conversion convertir(double quantite, Unite depuis, Unite vers) {
        if (depuis == vers) {
            return new Conversion(quantite, false);
        }
        for (Map<Unite, Double> famille : FAMILLES) {
            if (famille.containsKey(depuis) && famille.containsKey(vers)) {
                return new Conversion(quantite * famille.get(depuis) / famille.get(vers), false);
            }
        }
        if (DENOMBRABLES.contains(depuis) && DENOMBRABLES.contains(vers)) {
            return new Conversion(quantite, true);
        }
        return new Conversion(quantite * GRAMMES_APPROCHES.get(depuis) / GRAMMES_APPROCHES.get(vers), true);
    }

    /** Les quantités du catalogue sont des entiers : on arrondit au-dessus, car la recette en a besoin. */
    public static int arrondirAuDessus(double quantite) {
        return (int) Math.max(1, Math.ceil(quantite - TOLERANCE));
    }
}
