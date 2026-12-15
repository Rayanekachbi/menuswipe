package fr.miage.menuswipe.importation.domain.etiquetage;

import java.util.List;
import java.util.Objects;

/** Ce que l'étiqueteur sait d'une recette : son nom et les noms de ses ingrédients. */
public record RecetteAEtiqueter(String nom, List<String> ingredients) {

    public RecetteAEtiqueter {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de la recette à étiqueter est obligatoire.");
        }
        ingredients = List.copyOf(Objects.requireNonNull(ingredients, "Les ingrédients sont obligatoires."));
    }
}
