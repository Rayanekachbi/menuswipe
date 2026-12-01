package fr.miage.menuswipe.flux.application.port.out;

import fr.miage.menuswipe.flux.domain.model.RecetteCatalogue;

import java.util.List;

public interface CatalogueRecettes {

    /**
     * Identifiants de tous les ingrédients, sans doublons,
     * dans l'ordre numérique croissant de leurs identifiants en base.
     * Cet ordre définit les positions des ingrédients dans les vecteurs.
     */
    List<String> listerIngredientIdsOrdonnes();

    /**
     * Recettes du catalogue avec leurs ingrédients.
     * Chaque identifiant de recette apparaît une seule fois.
     * Retourne une liste vide si le catalogue est vide.
     */
    List<RecetteCatalogue> listerRecettes();
}