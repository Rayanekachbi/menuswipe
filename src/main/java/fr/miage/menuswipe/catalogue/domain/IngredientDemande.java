package fr.miage.menuswipe.catalogue.domain;

import java.util.Objects;

/** Ingrédient d'une ligne de recette à ajouter : déjà au catalogue, ou à créer en même temps que la recette. */
public sealed interface IngredientDemande {

    int LONGUEUR_NOM_MAX = 100;

    /** Ingrédient déjà présent au catalogue. */
    record Existant(long id) implements IngredientDemande {

        public Existant {
            if (id <= 0) {
                throw new IllegalArgumentException("L'identifiant d'un ingrédient est strictement positif.");
            }
        }
    }

    /** Ingrédient créé avec la recette, sans format de vente : il s'achète à la quantité exacte. */
    record Nouveau(String nom, Unite unite) implements IngredientDemande {

        public Nouveau {
            if (nom == null || nom.isBlank()) {
                throw new IllegalArgumentException("Le nom d'un nouvel ingrédient est obligatoire.");
            }
            nom = nom.strip();
            if (nom.length() > LONGUEUR_NOM_MAX) {
                throw new IllegalArgumentException(
                        "Le nom d'un ingrédient dépasse " + LONGUEUR_NOM_MAX + " caractères.");
            }
            Objects.requireNonNull(unite, "L'unité d'un nouvel ingrédient est obligatoire.");
        }
    }
}
