package fr.miage.menuswipe.catalogue.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.Immutable;

/** Ligne de la table recette (V2), en lecture seule. */
@Entity
@Immutable
@Table(name = "recette")
class RecetteJpa {

    @Id
    private Long id;

    @Column(nullable = false, length = 200)
    private String nom;

    @Column(nullable = false)
    private int portions;

    @OneToMany(mappedBy = "recette")
    private List<LigneRecetteJpa> lignes = new ArrayList<>();

    protected RecetteJpa() {
        // requis par JPA
    }

    Long getId() {
        return id;
    }

    String getNom() {
        return nom;
    }

    int getPortions() {
        return portions;
    }

    List<LigneRecetteJpa> getLignes() {
        return lignes;
    }
}
