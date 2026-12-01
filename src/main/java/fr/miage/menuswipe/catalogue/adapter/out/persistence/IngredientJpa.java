package fr.miage.menuswipe.catalogue.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

/** Ligne de la table ingredient (V2, V4), en lecture seule. */
@Entity
@Immutable
@Table(name = "ingredient")
class IngredientJpa {

    @Id
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    // chaîne plutôt qu'enum JPA : la colonne est un VARCHAR contrôlé par une contrainte CHECK
    @Column(nullable = false, length = 10)
    private String unite;

    @Column(name = "taille_paquet")
    private Integer taillePaquet;

    protected IngredientJpa() {
        // requis par JPA
    }

    Long getId() {
        return id;
    }

    String getNom() {
        return nom;
    }

    String getUnite() {
        return unite;
    }

    Integer getTaillePaquet() {
        return taillePaquet;
    }
}
