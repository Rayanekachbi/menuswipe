package fr.miage.menuswipe.catalogue.domain;

import java.util.Objects;
import java.util.OptionalInt;

/**
 * Ingrédient du catalogue.
 *
 * @param taillePaquet format de vente, dans l'unité de l'ingrédient ; absent si l'ingrédient
 *                     s'achète à la quantité exacte
 */
public record Ingredient(long id, String nom, Unite unite, OptionalInt taillePaquet) {

    public Ingredient {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'ingrédient est obligatoire.");
        }
        Objects.requireNonNull(unite, "L'unité de l'ingrédient est obligatoire.");
        Objects.requireNonNull(taillePaquet, "Le format de vente doit être renseigné, même vide.");
        if (taillePaquet.isPresent() && taillePaquet.getAsInt() <= 0) {
            throw new IllegalArgumentException("La taille de paquet doit être strictement positive.");
        }
    }
}
