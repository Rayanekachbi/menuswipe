package fr.miage.menuswipe.flux.domain.model;

import java.util.Set;

public record RecetteCatalogue(
        String recetteId,
        String nom,
        int portions,
        String source,
        String url,
        Set<String> ingredientIds
) {

    public RecetteCatalogue {
        verifierTexte(recetteId, "L'identifiant de la recette");
        verifierTexte(nom, "Le nom de la recette");
        verifierTexte(source, "La source de la recette");

        if (portions < 1) {
            throw new IllegalArgumentException(
                    "Le nombre de portions doit être positif."
            );
        }

        if (ingredientIds == null) {
            throw new IllegalArgumentException(
                    "L'ensemble des ingrédients est obligatoire."
            );
        }

        for (String ingredientId : ingredientIds) {
            verifierTexte(ingredientId, "L'identifiant d'un ingrédient");
        }

        ingredientIds = Set.copyOf(ingredientIds);

        if (url != null && url.isBlank()) {
            url = null;
        }
    }

    private static void verifierTexte(String valeur, String champ) {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(
                    champ + " est obligatoire."
            );
        }
    }
}