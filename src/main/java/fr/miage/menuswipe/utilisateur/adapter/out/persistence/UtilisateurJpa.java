package fr.miage.menuswipe.utilisateur.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

/** Ligne de la table utilisateur (V2), en lecture seule pour l'instant. */
@Entity
@Immutable
@Table(name = "utilisateur")
class UtilisateurJpa {

    @Id
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(name = "nb_personnes", nullable = false)
    private int nombrePersonnes;

    protected UtilisateurJpa() {
        // requis par JPA
    }

    Long getId() {
        return id;
    }

    String getNom() {
        return nom;
    }

    int getNombrePersonnes() {
        return nombrePersonnes;
    }
}
