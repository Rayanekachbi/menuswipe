package fr.miage.menuswipe.importation.adapter.out.persistence;

import fr.miage.menuswipe.importation.domain.SiteSource;
import fr.miage.menuswipe.importation.domain.suivi.CurseurImport;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Ligne de la table curseur_import (V7) : le rang de la prochaine recette à importer, par site. */
@Entity
@Table(name = "curseur_import")
class CurseurImportJpa {

    @Id
    @Column(length = 30)
    private String site;

    @Column(name = "prochain_rang", nullable = false)
    private int prochainRang;

    protected CurseurImportJpa() {
        // requis par JPA
    }

    CurseurImportJpa(CurseurImport curseur) {
        this.site = curseur.site().name();
        this.prochainRang = curseur.prochainRang();
    }

    void remplacer(CurseurImport curseur) {
        prochainRang = curseur.prochainRang();
    }

    CurseurImport versDomaine() {
        return new CurseurImport(SiteSource.valueOf(site), prochainRang);
    }
}
