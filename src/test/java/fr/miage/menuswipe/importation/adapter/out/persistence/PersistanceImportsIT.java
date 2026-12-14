package fr.miage.menuswipe.importation.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.miage.menuswipe.importation.domain.SiteSource;
import fr.miage.menuswipe.importation.domain.suivi.CurseurImport;
import fr.miage.menuswipe.importation.domain.suivi.Import;
import fr.miage.menuswipe.importation.domain.suivi.ImportIntrouvableException;
import fr.miage.menuswipe.importation.domain.suivi.IssueRecette;
import fr.miage.menuswipe.importation.domain.suivi.RapportImport;
import fr.miage.menuswipe.importation.domain.suivi.StatutImport;
import jakarta.persistence.PersistenceException;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@org.springframework.context.annotation.Import({DepotImportsJpa.class, DepotCurseursJpa.class})
class PersistanceImportsIT {

    private static final Instant DEBUT = Instant.parse("2026-12-08T10:00:00.123Z");
    private static final Instant FIN = Instant.parse("2026-12-08T10:01:30.456Z");

    @Autowired
    private DepotImportsJpa imports;

    @Autowired
    private DepotCurseursJpa curseurs;

    @Autowired
    private TestEntityManager entites;

    @Test
    void creeUnImportEnCoursQueLaBaseIdentifie() {
        Import cree = imports.creer(SiteSource.MARMITON, DEBUT);
        entites.clear();

        assertThat(cree.id()).isPositive();
        assertThat(imports.trouver(cree.id())).contains(
                new Import(cree.id(), SiteSource.MARMITON, StatutImport.EN_COURS, DEBUT, Optional.empty(),
                        RapportImport.vide()));
    }

    @Test
    void enregistreLAvancementPuisLaFinDeLImport() {
        Import cree = imports.creer(SiteSource.CUISINE_AZ, DEBUT);
        Import avance = cree.avecRapport(RapportImport.vide().avec(IssueRecette.IMPORTEE).avec(IssueRecette.DOUBLON));
        imports.enregistrer(avance);
        imports.enregistrer(avance.termine(FIN));
        entites.flush();
        entites.clear();

        Import relu = imports.trouver(cree.id()).orElseThrow();
        assertThat(relu.statut()).isEqualTo(StatutImport.TERMINE);
        assertThat(relu.fin()).contains(FIN);
        assertThat(relu.rapport()).isEqualTo(new RapportImport(1, 1, 0, 0));
    }

    @Test
    void unImportEnCoursNeBloqueQueSonSite() {
        Import marmiton = imports.creer(SiteSource.MARMITON, DEBUT);
        imports.creer(SiteSource.SEPT_CENT_CINQUANTE_G, DEBUT);

        assertThat(imports.existeEnCours(SiteSource.MARMITON)).isTrue();
        assertThat(imports.existeEnCours(SiteSource.CUISINE_AZ)).isFalse();
        assertThat(imports.trouverEnCours()).extracting(Import::site)
                .containsExactly(SiteSource.MARMITON, SiteSource.SEPT_CENT_CINQUANTE_G);

        imports.enregistrer(marmiton.echoue(FIN));

        assertThat(imports.existeEnCours(SiteSource.MARMITON)).isFalse();
        assertThat(imports.trouverEnCours()).extracting(Import::site).containsExactly(SiteSource.SEPT_CENT_CINQUANTE_G);
    }

    @Test
    void enregistrerUnImportInconnuEchoue() {
        Import inconnu = Import.demarre(987_654, SiteSource.MARMITON, DEBUT);

        assertThatThrownBy(() -> imports.enregistrer(inconnu)).isInstanceOf(ImportIntrouvableException.class);
        assertThat(imports.trouver(987_654)).isEmpty();
    }

    @Test
    void laBaseRefuseUnImportTermineSansFin() {
        assertThatThrownBy(() -> sql("insert into import_recettes "
                + "(site, statut, debut, importees, doublons, rejetees, erreurs) "
                + "values ('MARMITON', 'TERMINE', current_timestamp, 0, 0, 0, 0)"))
                .isInstanceOf(PersistenceException.class);
    }

    @Test
    void unSiteJamaisImporteRepartDuRangZeroPuisSonCurseurAvance() {
        assertThat(curseurs.trouver(SiteSource.MARMITON)).isEqualTo(CurseurImport.depart(SiteSource.MARMITON));

        curseurs.enregistrer(CurseurImport.depart(SiteSource.MARMITON).avancer(50));
        curseurs.enregistrer(curseurs.trouver(SiteSource.MARMITON).avancer(50));
        entites.flush();
        entites.clear();

        assertThat(curseurs.trouver(SiteSource.MARMITON).prochainRang()).isEqualTo(100);
        assertThat(curseurs.trouver(SiteSource.CUISINE_AZ).prochainRang()).isZero();
    }

    @Test
    void supprimerTousEffaceLHistoriqueEtRameneChaqueSiteAuRangZero() {
        Import termine = imports.creer(SiteSource.MARMITON, DEBUT);
        imports.enregistrer(termine.termine(FIN));
        curseurs.enregistrer(CurseurImport.depart(SiteSource.MARMITON).avancer(50));
        curseurs.enregistrer(CurseurImport.depart(SiteSource.CUISINE_AZ).avancer(100));
        entites.flush();

        imports.supprimerTous();
        curseurs.supprimerTous();
        entites.clear();

        assertThat(imports.trouver(termine.id())).isEmpty();
        assertThat(curseurs.trouver(SiteSource.MARMITON).prochainRang()).isZero();
        assertThat(curseurs.trouver(SiteSource.CUISINE_AZ).prochainRang()).isZero();
    }

    @Test
    void laBaseRefuseUnRangNegatifEtUnSiteInconnu() {
        assertThatThrownBy(() -> sql("insert into curseur_import (site, prochain_rang) values ('MARMITON', -1)"))
                .isInstanceOf(PersistenceException.class);
        assertThatThrownBy(() -> sql("insert into curseur_import (site, prochain_rang) values ('WIKIPEDIA', 0)"))
                .isInstanceOf(PersistenceException.class);
    }

    private void sql(String instruction) {
        entites.getEntityManager().createNativeQuery(instruction).executeUpdate();
    }
}
