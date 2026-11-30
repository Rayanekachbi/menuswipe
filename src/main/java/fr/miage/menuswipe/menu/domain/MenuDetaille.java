package fr.miage.menuswipe.menu.domain;

import fr.miage.menuswipe.catalogue.domain.Recette;
import java.util.List;
import java.util.Objects;

/** Menu enregistré, avec ses recettes complètes, dans l'ordre des repas. */
public record MenuDetaille(Menu menu, List<Recette> repas) {

    public MenuDetaille {
        Objects.requireNonNull(menu, "Le menu est obligatoire.");
        repas = List.copyOf(Objects.requireNonNull(repas, "Les repas sont obligatoires."));
        if (!menu.recettes().equals(repas.stream().map(Recette::id).toList())) {
            throw new IllegalArgumentException("Les repas ne correspondent pas aux recettes du menu.");
        }
    }

    public ListeCourses listeCourses() {
        return ListeCourses.pour(repas, menu.nombrePersonnes());
    }
}
