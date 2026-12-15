package fr.miage.menuswipe.importation.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.miage.menuswipe.catalogue.domain.Etiquettes;
import fr.miage.menuswipe.catalogue.domain.Ingredient;
import fr.miage.menuswipe.catalogue.domain.IngredientDemande;
import fr.miage.menuswipe.catalogue.domain.NouvelleRecette;
import fr.miage.menuswipe.catalogue.domain.Unite;
import fr.miage.menuswipe.importation.application.port.out.ExecuteurImports;
import fr.miage.menuswipe.importation.domain.SiteSource;
import fr.miage.menuswipe.importation.domain.etiquetage.RecetteAEtiqueter;
import fr.miage.menuswipe.importation.domain.suivi.Import;
import fr.miage.menuswipe.importation.domain.suivi.ImportDejaEnCoursException;
import fr.miage.menuswipe.importation.domain.suivi.ImportIntrouvableException;
import fr.miage.menuswipe.importation.domain.suivi.IssueRecette;
import fr.miage.menuswipe.importation.domain.suivi.RapportImport;
import fr.miage.menuswipe.importation.domain.suivi.StatutImport;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

class ServiceImportRecettesTest {

    private static final int TAILLE_LOT = 50;
    private static final Instant MAINTENANT = Instant.parse("2026-12-08T10:00:00Z");

    private final FauxPortsImport.Catalogue catalogue = new FauxPortsImport.Catalogue();
    private final FauxPortsImport.Listeur listeur = new FauxPortsImport.Listeur();
    private final FauxPortsImport.Pages pages = new FauxPortsImport.Pages();
    private final FauxPortsImport.Etiqueteur etiqueteur = new FauxPortsImport.Etiqueteur();
    private final FauxPortsImport.Imports imports = new FauxPortsImport.Imports();
    private final FauxPortsImport.Curseurs curseurs = new FauxPortsImport.Curseurs();
    private final FauxPortsImport.Journal journal = new FauxPortsImport.Journal();
    private final FauxPortsImport.Profils profils = new FauxPortsImport.Profils(catalogue);
    private final List<Runnable> enAttente = new ArrayList<>();

    /** Exécuteur synchrone : l'import est fini quand {@code lancer} rend la main. */
    private ServiceImportRecettes service() {
        return service(Runnable::run);
    }

    private ServiceImportRecettes service(ExecuteurImports executeur) {
        return new ServiceImportRecettes(List.of(listeur),
                new PortsRecette(catalogue, pages, pages, etiqueteur, journal),
                imports, curseurs, profils, executeur, Clock.fixed(MAINTENANT, ZoneOffset.UTC), TAILLE_LOT);
    }

    @Test
    void unClicImporte50RecettesEtLeSuivantLes50Suivantes() {
        publierRecettes(120);
        ServiceImportRecettes service = service();

        Import premier = service.consulter(service.lancer(SiteSource.MARMITON).id());
        Import deuxieme = service.consulter(service.lancer(SiteSource.MARMITON).id());
        Import troisieme = service.consulter(service.lancer(SiteSource.MARMITON).id());

        assertThat(premier.rapport()).isEqualTo(new RapportImport(50, 0, 0, 0));
        assertThat(deuxieme.rapport()).isEqualTo(new RapportImport(50, 0, 0, 0));
        assertThat(troisieme.rapport()).isEqualTo(new RapportImport(20, 0, 0, 0));
        // aucune recette reprise : 120 URL distinctes au catalogue, et aucune page relue
        assertThat(catalogue.recettesParUrl).hasSize(120);
        assertThat(pages.lectures).isEqualTo(120);
        assertThat(curseurs.trouver(SiteSource.MARMITON).prochainRang()).isEqualTo(120);
    }

    @Test
    void lesCompteursSontCoherentsEtLImportSeTermine() {
        pages.recette(url(1), "Poulet rôti", "1 poulet", "50 g de beurre");
        catalogue.recettesParUrl.put(url(2), null);              // déjà importée
        listeur.urls.add(url(3));                                // page sans JSON-LD Recipe
        pages.enErreur.add(url(4));                              // site indisponible
        listeur.urls.addAll(List.of(url(1), url(2), url(4)));

        Import fini = service().lancer(SiteSource.MARMITON);
        Import suivi = imports.trouver(fini.id()).orElseThrow();

        assertThat(suivi.statut()).isEqualTo(StatutImport.TERMINE);
        assertThat(suivi.fin()).contains(MAINTENANT);
        assertThat(suivi.rapport()).isEqualTo(new RapportImport(1, 1, 1, 1));
        assertThat(suivi.rapport().traitees()).isEqualTo(listeur.urls.size());
        assertThat(journal.issues).containsEntry(url(3), IssueRecette.REJETEE).containsEntry(url(4), IssueRecette.ERREUR);
    }

    @Test
    void uneRecetteDeMemeNomEtMemesIngredientsEstRefusee() {
        catalogue.ingredients.add(new Ingredient(1, "Poulet", Unite.G, OptionalInt.empty()));
        pages.recette(url(1), "Poulet rôti", "500 g de poulet");
        pages.recette(url(2), "Poulet  RÔTI", "1 kg de poulet");
        listeur.urls.addAll(List.of(url(1), url(2)));

        service().lancer(SiteSource.MARMITON);

        assertThat(journal.issues).containsEntry(url(1), IssueRecette.IMPORTEE).containsEntry(url(2), IssueRecette.DOUBLON);
    }

    @Test
    void unIngredientCreeEstRetrouveParLaRecetteSuivante() {
        pages.recette(url(1), "Soupe", "1 pincée de sel");
        pages.recette(url(2), "Purée", "2 pincées de sel");
        listeur.urls.addAll(List.of(url(1), url(2)));

        service().lancer(SiteSource.MARMITON);

        NouvelleRecette puree = catalogue.recettesParUrl.get(url(2));
        assertThat(catalogue.ingredients).extracting(Ingredient::nom).containsExactly("Sel");
        assertThat(puree.lignes()).containsExactly(new NouvelleRecette.Ligne(new IngredientDemande.Existant(100), 2));
    }

    @Test
    void lesEtiquettesPoseesSontEnregistreesAvecLaSourceEtLaDuree() {
        pages.recette(url(1), "Homard thermidor", "1 homard");
        listeur.urls.add(url(1));

        service().lancer(SiteSource.MARMITON);

        NouvelleRecette homard = catalogue.recettesParUrl.get(url(1));
        assertThat(homard.etiquettes()).isEqualTo(
                new Etiquettes(OptionalInt.of(3), OptionalInt.of(2), Optional.of("test")));
        assertThat(homard.source()).isEqualTo("Marmiton");
        assertThat(homard.photo()).contains(FauxPortsImport.PHOTO);
        assertThat(homard.dureePreparationMinutes()).hasValue(30);
    }

    @Test
    void lEtiqueteurRecoitLeNomDeLaRecetteEtSesIngredients() {
        pages.recette(url(1), "Homard thermidor", "1 homard", "50 g de beurre demi-sel");
        listeur.urls.add(url(1));

        service().lancer(SiteSource.MARMITON);

        assertThat(etiqueteur.recettes)
                .containsExactly(new RecetteAEtiqueter("Homard thermidor", List.of("Homard", "Beurre demi-sel")));
    }

    @Test
    void unNiveauInconnuDeLEtiqueteurResteInconnu() {
        etiqueteur.etiquettes = new Etiquettes(OptionalInt.empty(), OptionalInt.of(3), Optional.of("test"));
        pages.recette(url(1), "Salade", "1 salade");
        listeur.urls.add(url(1));

        service().lancer(SiteSource.MARMITON);

        Etiquettes etiquettes = catalogue.recettesParUrl.get(url(1)).etiquettes();
        assertThat(etiquettes.niveauPrix()).isEmpty();
        assertThat(etiquettes.niveauHealthy()).hasValue(3);
    }

    @Test
    void unModeleIndisponibleNEmpechePasLImportEtNEstPlusAppeleApresTroisEchecs() {
        etiqueteur.indisponible = true;
        publierRecettes(5);

        Import fini = service().lancer(SiteSource.MARMITON);

        assertThat(imports.trouver(fini.id()).orElseThrow().rapport().importees()).isEqualTo(5);
        assertThat(catalogue.recettesParUrl.values()).allMatch(r -> r.etiquettes().equals(Etiquettes.inconnues()));
        assertThat(etiqueteur.appels).isEqualTo(TraitementRecette.ECHECS_ETIQUETAGE_MAX);
    }

    @Test
    void unRapprochementAmbiguEstEcritDansLeJournal() {
        catalogue.ingredients.add(new Ingredient(1, "aaaaaaaaab", Unite.G, OptionalInt.empty()));
        catalogue.ingredients.add(new Ingredient(2, "aaaaaaaaac", Unite.G, OptionalInt.empty()));
        pages.recette(url(1), "Test", "10 g de aaaaaaaaaa");
        listeur.urls.add(url(1));

        service().lancer(SiteSource.MARMITON);

        assertThat(journal.aVerifier).singleElement().asString().contains("concurrent");
        assertThat(catalogue.recettesParUrl.get(url(1)).lignes())
                .containsExactly(new NouvelleRecette.Ligne(new IngredientDemande.Existant(1), 10));
    }

    @Test
    void unSecondClicPendantLImportEstRefuse() {
        publierRecettes(3);
        ServiceImportRecettes service = service(enAttente::add);

        Import enCours = service.lancer(SiteSource.MARMITON);

        assertThat(enCours.statut()).isEqualTo(StatutImport.EN_COURS);
        assertThatThrownBy(() -> service.lancer(SiteSource.MARMITON)).isInstanceOf(ImportDejaEnCoursException.class);

        enAttente.forEach(Runnable::run);
        assertThat(service.consulter(enCours.id()).statut()).isEqualTo(StatutImport.TERMINE);
        assertThat(service.lancer(SiteSource.MARMITON).statut()).isEqualTo(StatutImport.EN_COURS);
    }

    @Test
    void unListingIllisibleFaitEchouerLImportSansAvancerLeCurseur() {
        listeur.enPanne = true;

        Import fini = service().lancer(SiteSource.MARMITON);

        assertThat(imports.trouver(fini.id()).orElseThrow().statut()).isEqualTo(StatutImport.ECHOUE);
        assertThat(curseurs.trouver(SiteSource.MARMITON).prochainRang()).isZero();
        assertThat(journal.echecs).hasSize(1);
    }

    @Test
    void unArretPendantLImportLeFaitEchouerSansAvancerLeCurseur() {
        publierRecettes(3);
        pages.arretPendant = url(2);
        try {
            Import fini = service().lancer(SiteSource.MARMITON);

            Import suivi = imports.trouver(fini.id()).orElseThrow();
            assertThat(suivi.statut()).isEqualTo(StatutImport.ECHOUE);
            assertThat(suivi.rapport()).isEqualTo(new RapportImport(1, 0, 0, 1));
            assertThat(pages.lectures).isEqualTo(2);
            assertThat(curseurs.trouver(SiteSource.MARMITON).prochainRang()).isZero();
        } finally {
            Thread.interrupted(); // efface le drapeau : les tests suivants tournent sur le même fil
        }
    }

    @Test
    void auDemarrageUnImportResteEnCoursEstMarqueEchoue() {
        publierRecettes(1);
        ServiceImportRecettes service = service(enAttente::add);
        Import interrompu = service.lancer(SiteSource.MARMITON);

        service.interrompreImportsEnCours();

        assertThat(service.consulter(interrompu.id()).statut()).isEqualTo(StatutImport.ECHOUE);
    }

    @Test
    void supprimerEffaceLesProfilsAvantLesRecettesPuisLImportRepartDuDebut() {
        publierRecettes(3);
        ServiceImportRecettes service = service();
        service.lancer(SiteSource.MARMITON);

        service.supprimer();

        // les profils sont effacés quand les 3 recettes qu'ils désignent sont encore là
        assertThat(profils.recettesAuCatalogue).containsExactly(3);
        assertThat(catalogue.recettesParUrl).isEmpty();
        assertThat(imports.parId).isEmpty();
        assertThat(curseurs.trouver(SiteSource.MARMITON).prochainRang()).isZero();
        assertThat(service.consulter(service.lancer(SiteSource.MARMITON).id()).rapport())
                .isEqualTo(new RapportImport(3, 0, 0, 0));
    }

    @Test
    void reimporterLesMemesRecettesApresSuppressionNeCreeAucunIngredient() {
        for (int i = 1; i <= 3; i++) {
            pages.recette(url(i), "Recette " + i, "100 g de farine", i + " oignons rouges", "1 pincée de sel");
            listeur.urls.add(url(i));
        }
        ServiceImportRecettes service = service();
        service.lancer(SiteSource.MARMITON);
        List<Ingredient> avant = catalogue.ingredients();

        service.supprimer();
        Import reimport = service.consulter(service.lancer(SiteSource.MARMITON).id());

        // les ingrédients gardés sont retrouvés à l'identique : aucun doublon, mêmes identifiants
        assertThat(reimport.rapport()).isEqualTo(new RapportImport(3, 0, 0, 0));
        assertThat(catalogue.ingredients()).isEqualTo(avant);
        assertThat(catalogue.recettesParUrl.values()).allSatisfy(recette -> assertThat(recette.lignes())
                .allSatisfy(ligne -> assertThat(ligne.ingredient()).isInstanceOf(IngredientDemande.Existant.class)));
    }

    @Test
    void supprimerPendantUnImportEstRefuseSansRienEffacer() {
        publierRecettes(60);
        ServiceImportRecettes service = service(enAttente::add);
        service.lancer(SiteSource.MARMITON);
        enAttente.removeFirst().run();
        service.lancer(SiteSource.MARMITON);

        assertThatThrownBy(service::supprimer)
                .isInstanceOf(ImportDejaEnCoursException.class)
                .hasMessageContaining("Marmiton");
        assertThat(profils.recettesAuCatalogue).isEmpty();
        assertThat(catalogue.recettesParUrl).hasSize(TAILLE_LOT);
        assertThat(curseurs.trouver(SiteSource.MARMITON).prochainRang()).isEqualTo(TAILLE_LOT);
        assertThat(imports.parId).hasSize(2);
    }

    @Test
    void unRetraitInterrompuNePerdAucuneRecetteEtUnSecondAppelLeTermine() {
        publierRecettes(3);
        ServiceImportRecettes service = service();
        service.lancer(SiteSource.MARMITON);
        catalogue.retraitEnPanne = true;

        assertThatThrownBy(service::supprimer).isInstanceOf(IllegalStateException.class);

        // curseur déjà à zéro : l'import suivant relirait ces recettes, comptées en doublons, sans en sauter
        assertThat(catalogue.recettesParUrl).hasSize(3);
        assertThat(curseurs.trouver(SiteSource.MARMITON).prochainRang()).isZero();
        catalogue.retraitEnPanne = false;
        service.supprimer();
        assertThat(catalogue.recettesParUrl).isEmpty();
    }

    @Test
    void unImportInconnuEstIntrouvable() {
        assertThatThrownBy(() -> service().consulter(42)).isInstanceOf(ImportIntrouvableException.class);
    }

    @Test
    void unSiteSansListingEstRefuse() {
        assertThatThrownBy(() -> service().lancer(SiteSource.CUISINE_AZ)).isInstanceOf(IllegalArgumentException.class);
    }

    private void publierRecettes(int nombre) {
        for (int i = 1; i <= nombre; i++) {
            pages.recette(url(i), "Recette " + i, "100 g de farine");
            listeur.urls.add(url(i));
        }
    }

    private static String url(int numero) {
        return "https://www.marmiton.org/recettes/recette_test_" + numero + ".aspx";
    }
}
