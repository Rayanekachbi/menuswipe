package fr.miage.menuswipe.menu.adapter.out.persistence;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Ligne de la table menu (V4, V5). */
@Entity
@Table(name = "menu")
class MenuJpa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "utilisateur_id", nullable = false, unique = true)
    private long utilisateurId;

    @Column(name = "nb_personnes", nullable = false)
    private int nombrePersonnes;

    @Column(name = "cree_le", nullable = false)
    private Instant creeLe;

    // les repas gardent l'ordre de validation : leur identifiant croît à l'insertion
    @OneToMany(mappedBy = "menu", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<RepasJpa> repas = new ArrayList<>();

    protected MenuJpa() {
        // requis par JPA
    }

    MenuJpa(long utilisateurId) {
        this.utilisateurId = utilisateurId;
    }

    /** Remplace tout le contenu du menu : les anciens repas sont supprimés (orphanRemoval). */
    void remplacer(List<Long> recettes, int nombrePersonnes, Instant creeLe) {
        this.nombrePersonnes = nombrePersonnes;
        this.creeLe = creeLe;
        repas.clear();
        recettes.forEach(recette -> repas.add(new RepasJpa(this, recette)));
    }

    int getNombrePersonnes() {
        return nombrePersonnes;
    }

    Instant getCreeLe() {
        return creeLe;
    }

    List<RepasJpa> getRepas() {
        return repas;
    }
}
