package fr.miage.menuswipe.menu.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Ligne de la table repas (V4). La recette est référencée par son identifiant seulement :
 * le catalogue appartient à un autre module, qui n'est consulté que par ses ports.
 */
@Entity
@Table(name = "repas")
class RepasJpa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "menu_id")
    private MenuJpa menu;

    @Column(name = "recette_id", nullable = false)
    private long recetteId;

    protected RepasJpa() {
        // requis par JPA
    }

    RepasJpa(MenuJpa menu, long recetteId) {
        this.menu = menu;
        this.recetteId = recetteId;
    }

    long getRecetteId() {
        return recetteId;
    }
}
