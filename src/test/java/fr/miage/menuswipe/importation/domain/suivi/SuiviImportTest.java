package fr.miage.menuswipe.importation.domain.suivi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.miage.menuswipe.importation.domain.SiteSource;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class SuiviImportTest {

    private static final Instant DEBUT = Instant.parse("2026-12-08T10:00:00Z");

    @Test
    void chaqueIssueCompteDansUnSeulCompteur() {
        RapportImport rapport = RapportImport.vide();
        for (IssueRecette issue : IssueRecette.values()) {
            rapport = rapport.avec(issue);
        }
        rapport = rapport.avec(IssueRecette.IMPORTEE);

        assertThat(rapport).isEqualTo(new RapportImport(2, 1, 1, 1));
        assertThat(rapport.traitees()).isEqualTo(5);
    }

    @Test
    void unImportEnCoursNAPasDeFinEtUnImportFiniEnA() {
        Import enCours = Import.demarre(1, SiteSource.MARMITON, DEBUT);
        Import termine = enCours.termine(DEBUT.plusSeconds(60));

        assertThat(enCours.fin()).isEmpty();
        assertThat(termine.statut()).isEqualTo(StatutImport.TERMINE);
        assertThat(termine.fin()).contains(DEBUT.plusSeconds(60));
        assertThatThrownBy(() -> new Import(1, SiteSource.MARMITON, StatutImport.EN_COURS, DEBUT,
                Optional.of(DEBUT), RapportImport.vide())).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void unImportFiniNeChangePlus() {
        Import echoue = Import.demarre(1, SiteSource.CUISINE_AZ, DEBUT).echoue(DEBUT);

        assertThatThrownBy(() -> echoue.termine(DEBUT)).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> echoue.avecRapport(RapportImport.vide())).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void laFinNePrecedePasLeDebut() {
        Import enCours = Import.demarre(1, SiteSource.MARMITON, DEBUT);

        assertThatThrownBy(() -> enCours.termine(DEBUT.minusSeconds(1))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void leCurseurAvanceSansJamaisReculer() {
        CurseurImport curseur = CurseurImport.depart(SiteSource.SEPT_CENT_CINQUANTE_G).avancer(50).avancer(50);

        assertThat(curseur.prochainRang()).isEqualTo(100);
        assertThatThrownBy(() -> curseur.avancer(-1)).isInstanceOf(IllegalArgumentException.class);
    }
}
