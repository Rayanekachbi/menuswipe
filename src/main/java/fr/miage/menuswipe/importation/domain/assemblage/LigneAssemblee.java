package fr.miage.menuswipe.importation.domain.assemblage;

import fr.miage.menuswipe.catalogue.domain.IngredientDemande;
import java.util.Objects;

/**
 * Ligne prête pour le catalogue : un ingrédient existant ou à créer, avec sa quantité entière.
 *
 * @param nom nom de l'ingrédient, existant ou à créer, pour décrire la recette à Laya
 */
public record LigneAssemblee(IngredientDemande ingredient, String nom, int quantite) {

    public LigneAssemblee {
        Objects.requireNonNull(ingredient);
        Objects.requireNonNull(nom);
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité d'une ligne doit être strictement positive.");
        }
    }
}
