package fr.miage.menuswipe.menu.application.service;

import static fr.miage.menuswipe.menu.domain.RecetteBuilder.ingredient;
import static fr.miage.menuswipe.menu.domain.RecetteBuilder.recette;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.miage.menuswipe.catalogue.domain.Recette;
import fr.miage.menuswipe.menu.application.port.out.MenuRepository;
import fr.miage.menuswipe.menu.application.service.FauxAdaptateurs.ComposeurEspion;
import fr.miage.menuswipe.menu.application.service.FauxAdaptateurs.FaussesPreferences;
import fr.miage.menuswipe.menu.application.service.FauxAdaptateurs.FauxCatalogue;
import fr.miage.menuswipe.menu.application.service.FauxAdaptateurs.FauxUtilisateurs;
import fr.miage.menuswipe.menu.domain.ParametresGeneration;
import fr.miage.menuswipe.menu.domain.PasAssezDeRecettesAimeesException;
import fr.miage.menuswipe.menu.domain.PasAssezDeRecettesJamaisSwipeesException;
import fr.miage.menuswipe.menu.domain.PropositionMenu;
import fr.miage.menuswipe.menu.domain.RecetteCandidate;
import fr.miage.menuswipe.menu.domain.RepasPropose;
import fr.miage.menuswipe.menu.domain.UtilisateurInconnuException;
import fr.miage.menuswipe.utilisateur.domain.Utilisateur;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class GenerationMenuServiceTest {

    private static final long UTILISATEUR = 1;
    private static final long INCONNU = 99;
    private static final int NOMBRE_RECETTES_CATALOGUE = 30;
    private static final int NOMBRE_INGREDIENTS = 6;
    private static final double PENALITE = 0.35;

    private final FauxUtilisateurs utilisateurs = new FauxUtilisateurs().avec(new Utilisateur(UTILISATEUR, "Démo", 2));
    private final FauxCatalogue catalogue = new FauxCatalogue().avec(catalogueDeTest());
    private final FaussesPreferences preferences = new FaussesPreferences();
    private final ComposeurEspion composeur = new ComposeurEspion();

    @Test
    void utilisateurInconnuRefuse() {
        preferences.aimees(identifiants(1, 15));

        assertThatThrownBy(() -> service(1).generer(INCONNU, parametres(3, 0)))
                .isInstanceOf(UtilisateurInconnuException.class);
    }

    @Test
    void sousQuinzeRecettesAimeesLaGenerationEstRefusee() {
        preferences.aimees(identifiants(1, 14));

        assertThatThrownBy(() -> generer(3, 0))
                .isInstanceOfSatisfying(PasAssezDeRecettesAimeesException.class, e -> {
                    assertThat(e.nombreAimees()).isEqualTo(14);
                    assertThat(e.seuil()).isEqualTo(15);
                })
                .hasMessageContaining("continuez à swiper");
    }

    @Test
    void lesDoublonsDeF1NeComptentPasPourLeSeuil() {
        preferences.aimees(Stream.concat(identifiants(1, 14).stream(), identifiants(1, 5).stream()).toList());

        assertThatThrownBy(() -> generer(3, 0)).isInstanceOf(PasAssezDeRecettesAimeesException.class);
    }

    @Test
    void quinzeRecettesAimeesSuffisentPourQuatorzeRepas() {
        preferences.aimees(identifiants(1, 15));

        assertThat(generer(14, 0).repas()).hasSize(14);
    }

    @Test
    void seulesLesRecettesAimeesSontCandidates() {
        preferences.aimees(identifiants(1, 15));

        PropositionMenu proposition = generer(7, 0);

        assertThat(idsCandidates()).containsExactlyInAnyOrderElementsOf(identifiants(1, 15));
        assertThat(proposition.identifiantsRecettes()).allMatch(id -> id <= 15);
    }

    @Test
    void auDelaDeVingtRecettesAimeesVingtCandidatesSontTirees() {
        preferences.aimees(identifiants(1, NOMBRE_RECETTES_CATALOGUE));

        generer(7, 0);

        assertThat(idsCandidates()).hasSize(20).doesNotHaveDuplicates()
                .isSubsetOf(identifiants(1, NOMBRE_RECETTES_CATALOGUE));
    }

    @Test
    void lEchantillonChangeDUneGenerationALAutre() {
        preferences.aimees(identifiants(1, NOMBRE_RECETTES_CATALOGUE));

        service(1).generer(UTILISATEUR, parametres(7, 0));
        List<Long> premier = idsCandidates();
        service(2).generer(UTILISATEUR, parametres(7, 0));

        assertThat(idsCandidates()).isNotEqualTo(premier);
    }

    @Test
    void memeGraineMemeProposition() {
        preferences.aimees(identifiants(1, 25)).jamaisSwipees(identifiants(26, 30));

        assertThat(service(7).generer(UTILISATEUR, parametres(10, 2)))
                .isEqualTo(service(7).generer(UTILISATEUR, parametres(10, 2)));
    }

    @Test
    void lesUtilitesDeF1SontTransmisesAuComposeur() {
        preferences.aimees(identifiants(1, 15)).utilite(5, 0.9);

        generer(3, 0);

        assertThat(composeur.dernierProbleme().candidates())
                .filteredOn(c -> c.id() == 5).extracting(RecetteCandidate::utilite).containsExactly(0.9);
    }

    @Test
    void lesRepasAventureSontDesRecettesJamaisSwipees() {
        preferences.aimees(identifiants(1, 15)).jamaisSwipees(identifiants(26, 30));

        PropositionMenu proposition = generer(5, 2);

        List<RepasPropose> aventure = proposition.repas().stream().filter(RepasPropose::aventure).toList();
        assertThat(aventure).hasSize(2)
                .allMatch(r -> identifiants(26, 30).contains(r.candidate().id()));
        assertThat(proposition.repas()).hasSize(5);
    }

    @Test
    void pasAssezDeRecettesJamaisSwipeesPourLAventure() {
        preferences.aimees(identifiants(1, 15)).jamaisSwipees(List.of(26L));

        assertThatThrownBy(() -> generer(5, 2))
                .isInstanceOf(PasAssezDeRecettesJamaisSwipeesException.class)
                .hasMessageContaining("déjà tout vu");
    }

    @Test
    void uneUtiliteHorsDeZeroUnVenantDeF1EstRefusee() {
        preferences.aimees(identifiants(1, 15)).utilite(3, 1.5);

        assertThatThrownBy(() -> generer(3, 0)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void uneRecetteAimeeAbsenteDuCatalogueEstUneIncoherence() {
        preferences.aimees(Stream.concat(identifiants(1, 14).stream(), Stream.of(INCONNU)).toList());

        assertThatThrownBy(() -> generer(3, 0))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("absente du catalogue");
    }

    /** Critère « générer n'écrit rien en base » : le service n'a aucun accès au stockage des menus. */
    @Test
    void laGenerationNAAucunAccesAuStockageDesMenus() {
        assertThat(Arrays.stream(GenerationMenuService.class.getConstructors())
                .flatMap(constructeur -> Arrays.stream(constructeur.getParameterTypes())))
                .doesNotContain(MenuRepository.class);
    }

    private PropositionMenu generer(int nombreRepas, int nombreRepasAventure) {
        return service(1).generer(UTILISATEUR, parametres(nombreRepas, nombreRepasAventure));
    }

    private GenerationMenuService service(long graine) {
        return new GenerationMenuService(utilisateurs, catalogue, preferences, composeur, PENALITE,
                new Random(graine));
    }

    private static ParametresGeneration parametres(int nombreRepas, int nombreRepasAventure) {
        return new ParametresGeneration(nombreRepas, 2, nombreRepasAventure);
    }

    private List<Long> idsCandidates() {
        return composeur.dernierProbleme().candidates().stream().map(RecetteCandidate::id).toList();
    }

    private static List<Long> identifiants(long premier, long dernier) {
        return LongStream.rangeClosed(premier, dernier).boxed().toList();
    }

    /** Recettes qui partagent quelques ingrédients, pour que les restes départagent les menus. */
    private static List<Recette> catalogueDeTest() {
        return identifiants(1, NOMBRE_RECETTES_CATALOGUE).stream()
                .map(id -> recette(id, "Recette " + id)
                        .avec(ingredient(id % NOMBRE_INGREDIENTS + 1, "Ingrédient " + (id % NOMBRE_INGREDIENTS), 500),
                                100 + id.intValue() * 10)
                        .construire())
                .toList();
    }
}
