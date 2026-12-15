package fr.miage.menuswipe.catalogue.domain;

import java.util.Objects;
import java.util.Set;

/** Nom et ingrédients d'une recette : ce qui suffit pour repérer un doublon de contenu (F4). */
public record CompositionRecette(long recetteId, String nom, Set<Long> ingredientIds) {

    public CompositionRecette {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de la recette est obligatoire.");
        }
        ingredientIds = Set.copyOf(Objects.requireNonNull(ingredientIds, "Les ingrédients sont obligatoires."));
    }
}
