package fr.miage.menuswipe.catalogue.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

/** Clé composite de recette_ingredient : une recette contient chaque ingrédient au plus une fois. */
@Embeddable
class LigneRecetteCle implements Serializable {

    @Column(name = "recette_id")
    private Long recetteId;

    @Column(name = "ingredient_id")
    private Long ingredientId;

    protected LigneRecetteCle() {
        // requis par JPA
    }

    @Override
    public boolean equals(Object autre) {
        return autre instanceof LigneRecetteCle cle
                && Objects.equals(recetteId, cle.recetteId)
                && Objects.equals(ingredientId, cle.ingredientId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(recetteId, ingredientId);
    }
}
