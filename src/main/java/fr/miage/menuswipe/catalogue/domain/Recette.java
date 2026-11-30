package fr.miage.menuswipe.catalogue.domain;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Recette du catalogue : ses quantités sont données pour {@code portions} personnes. */
public record Recette(long id, String nom, int portions, List<LigneRecette> lignes) {

    public Recette {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de la recette est obligatoire.");
        }
        if (portions <= 0) {
            throw new IllegalArgumentException("Le nombre de portions doit être strictement positif.");
        }
        lignes = List.copyOf(Objects.requireNonNull(lignes, "Les lignes de la recette sont obligatoires."));
        verifierIngredientsDistincts(lignes);
    }

    private static void verifierIngredientsDistincts(List<LigneRecette> lignes) {
        Set<Long> vus = new HashSet<>();
        for (LigneRecette ligne : lignes) {
            if (!vus.add(ligne.ingredient().id())) {
                throw new IllegalArgumentException(
                        "L'ingrédient " + ligne.ingredient().nom() + " apparaît deux fois dans la recette.");
            }
        }
    }
}
