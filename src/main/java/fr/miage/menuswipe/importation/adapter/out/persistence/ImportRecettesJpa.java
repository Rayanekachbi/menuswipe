package fr.miage.menuswipe.importation.adapter.out.persistence;

import fr.miage.menuswipe.importation.domain.SiteSource;
import fr.miage.menuswipe.importation.domain.suivi.Import;
import fr.miage.menuswipe.importation.domain.suivi.RapportImport;
import fr.miage.menuswipe.importation.domain.suivi.StatutImport;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Optional;

/** Ligne de la table import_recettes (V7) : le suivi d'un import, lu par le front pendant qu'il avance. */
@Entity
@Table(name = "import_recettes")
class ImportRecettesJpa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // chaînes plutôt qu'enums JPA : les colonnes sont des VARCHAR contrôlés par des contraintes CHECK
    @Column(nullable = false, length = 30)
    private String site;

    @Column(nullable = false, length = 10)
    private String statut;

    @Column(nullable = false)
    private Instant debut;

    private Instant fin;

    @Column(nullable = false)
    private int importees;

    @Column(nullable = false)
    private int doublons;

    @Column(nullable = false)
    private int rejetees;

    @Column(nullable = false)
    private int erreurs;

    protected ImportRecettesJpa() {
        // requis par JPA
    }

    /** Import qui démarre : son identifiant est attribué par la base. */
    ImportRecettesJpa(SiteSource site, Instant debut) {
        this.site = site.name();
        this.statut = StatutImport.EN_COURS.name();
        this.debut = debut;
    }

    /** Le site et le début ne changent jamais : seuls le statut, la fin et les compteurs évoluent. */
    void remplacer(Import suivi) {
        statut = suivi.statut().name();
        fin = suivi.fin().orElse(null);
        importees = suivi.rapport().importees();
        doublons = suivi.rapport().doublons();
        rejetees = suivi.rapport().rejetees();
        erreurs = suivi.rapport().erreurs();
    }

    Import versDomaine() {
        return new Import(id, SiteSource.valueOf(site), StatutImport.valueOf(statut), debut,
                Optional.ofNullable(fin), new RapportImport(importees, doublons, rejetees, erreurs));
    }
}
