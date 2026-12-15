package fr.miage.menuswipe.catalogue.domain;

import java.util.List;
import java.util.Objects;

/**
 * Résultat de l'ajout d'une recette.
 *
 * @param ingredientsCrees ingrédients créés avec elle, pour que les recettes suivantes du même import les retrouvent
 */
public record RecetteAjoutee(long recetteId, List<Ingredient> ingredientsCrees) {

    public RecetteAjoutee {
        if (recetteId <= 0) {
            throw new IllegalArgumentException("L'identifiant d'une recette est strictement positif.");
        }
        ingredientsCrees = List.copyOf(Objects.requireNonNull(ingredientsCrees));
    }
}
