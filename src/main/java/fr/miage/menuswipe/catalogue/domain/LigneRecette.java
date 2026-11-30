package fr.miage.menuswipe.catalogue.domain;

import java.util.Objects;

/** Quantité d'un ingrédient dans une recette, pour le nombre de portions de la recette. */
public record LigneRecette(Ingredient ingredient, int quantite) {

    public LigneRecette {
        Objects.requireNonNull(ingredient, "L'ingrédient est obligatoire.");
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité d'un ingrédient doit être strictement positive.");
        }
    }
}
