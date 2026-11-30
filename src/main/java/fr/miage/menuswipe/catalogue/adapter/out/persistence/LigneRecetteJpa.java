package fr.miage.menuswipe.catalogue.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

/** Ligne de la table recette_ingredient (V2), en lecture seule. */
@Entity
@Immutable
@Table(name = "recette_ingredient")
class LigneRecetteJpa {

    @EmbeddedId
    private LigneRecetteCle cle;

    @MapsId("recetteId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recette_id")
    private RecetteJpa recette;

    @MapsId("ingredientId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ingredient_id")
    private IngredientJpa ingredient;

    @Column(nullable = false)
    private int quantite;

    protected LigneRecetteJpa() {
        // requis par JPA
    }

    IngredientJpa getIngredient() {
        return ingredient;
    }

    int getQuantite() {
        return quantite;
    }
}
