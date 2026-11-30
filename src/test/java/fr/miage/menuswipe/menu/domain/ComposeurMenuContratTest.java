package fr.miage.menuswipe.menu.domain;

import static fr.miage.menuswipe.menu.domain.ExempleFiche.CARBONARA;
import static fr.miage.menuswipe.menu.domain.ExempleFiche.CURRY;
import static fr.miage.menuswipe.menu.domain.ExempleFiche.GRATIN;
import static fr.miage.menuswipe.menu.domain.ExempleFiche.PENALITE;
import static fr.miage.menuswipe.menu.domain.ExempleFiche.PORTIONS;
import static fr.miage.menuswipe.menu.domain.RecetteBuilder.ingredient;
import static fr.miage.menuswipe.menu.domain.RecetteBuilder.ingredientSansPaquet;
import static fr.miage.menuswipe.menu.domain.RecetteBuilder.recette;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.assertj.core.api.Assertions.within;

import fr.miage.menuswipe.catalogue.domain.Ingredient;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/**
 * Contrat de tout {@link ComposeurMenu} : chaque implémentation hérite de ces tests
 * (branch-and-bound de l'application, recherche exhaustive de référence).
 */
abstract class ComposeurMenuContratTest {

    static final double PRECISION = 1e-9;

    protected abstract ComposeurMenu composeur();

    @Test
    void exempleDeLaFicheLeGratinBatLeCurryMieuxNote() {
        PropositionMenu proposition = composer(List.of(CARBONARA, CURRY, GRATIN), List.of(), 2, PENALITE);

        assertThat(proposition.identifiantsRecettes()).containsExactlyInAnyOrder(CARBONARA.id(), GRATIN.id());
        assertThat(proposition.restes()).isCloseTo(0.65, within(PRECISION));
        assertThat(proposition.score()).isCloseTo(1.2725, within(PRECISION));
    }

    @Test
    void sansPenaliteLeMenuReunitLesMeilleuresUtilites() {
        PropositionMenu proposition = composer(List.of(GRATIN, CURRY, CARBONARA), List.of(), 2, 0);

        assertThat(proposition.identifiantsRecettes()).containsExactlyInAnyOrder(CARBONARA.id(), CURRY.id());
    }

    @Test
    void menuDUnSeulRepas() {
        PropositionMenu proposition = composer(List.of(CARBONARA, CURRY, GRATIN), List.of(), 1, PENALITE);

        assertThat(proposition.identifiantsRecettes()).containsExactly(CARBONARA.id());
        assertThat(proposition.score()).isCloseTo(0.80 - PENALITE * 0.2, within(PRECISION));
    }

    @Test
    void unDoublonEstChoisiQuandIlFinitUnPaquet() {
        PropositionMenu proposition = composer(quatreRecettesQuiEntamentChacuneUnDemiPaquet(), List.of(), 4, PENALITE);

        assertThat(proposition.repas()).hasSize(4);
        assertThat(compter(proposition.identifiantsRecettes()).values()).containsExactlyInAnyOrder(2L, 1L, 1L);
        assertThat(proposition.restes()).isCloseTo(1.0, within(PRECISION));
    }

    @Test
    void aucunDoublonEnDessousDeQuatreRepas() {
        PropositionMenu proposition = composer(quatreRecettesQuiEntamentChacuneUnDemiPaquet(), List.of(), 3, PENALITE);

        assertThat(proposition.identifiantsRecettes()).doesNotHaveDuplicates().hasSize(3);
    }

    @Test
    void lesRestesSontOptimisesAutourDesRepasAventure() {
        Ingredient pates = ingredient(1, "Pâtes", 500);
        RecetteCandidate aventure = recette(100, "Pâtes à la truffe").avec(pates, 400).notee(0.5);
        RecetteCandidate finitLesPates = recette(1, "Salade de pâtes").avec(pates, 100).notee(0.60);
        RecetteCandidate mieuxNoteeMaisSansLien = recette(2, "Riz cantonais").avec(ingredient(2, "Riz", 1000), 300)
                .notee(0.62);

        PropositionMenu proposition = composer(List.of(finitLesPates, mieuxNoteeMaisSansLien), List.of(aventure), 2,
                PENALITE);

        assertThat(proposition.repas()).extracting(r -> r.candidate().id(), RepasPropose::aventure)
                .containsExactly(tuple(100L, true), tuple(1L, false));
        assertThat(proposition.restes()).isZero();
    }

    @Test
    void menuEntierementComposeDeRepasAventure() {
        RecetteCandidate aventure = recette(100, "Recette inédite").avec(ingredientSansPaquet(1, "Œuf"), 2).notee(0.3);

        PropositionMenu proposition = composer(List.of(CARBONARA, GRATIN), List.of(aventure), 1, PENALITE);

        assertThat(proposition.identifiantsRecettes()).containsExactly(100L);
        assertThat(proposition.repas().get(0).aventure()).isTrue();
    }

    @Test
    void memeProblemeMemeMenu() {
        ProblemeComposition probleme = new ProblemeComposition(List.of(CARBONARA, CURRY, GRATIN), List.of(), 2,
                PORTIONS, PENALITE);

        assertThat(composeur().composer(probleme)).isEqualTo(composeur().composer(probleme));
    }

    /** Propriétés sur de petits problèmes aléatoires, à graine fixe pour qu'un échec soit reproductible. */
    @Test
    void invariantsRespectesSurDesProblemesAleatoires() {
        GenerateurDeProblemes generateur = new GenerateurDeProblemes(new Random(42));
        for (int essai = 0; essai < 200; essai++) {
            ProblemeComposition probleme = generateur.petitProblemeAuHasard();

            verifierInvariants(probleme, composeur().composer(probleme));
        }
    }

    static void verifierInvariants(ProblemeComposition probleme, PropositionMenu proposition) {
        List<Long> identifiants = proposition.identifiantsRecettes();
        int nombreAventure = probleme.repasAventure().size();
        Map<Long, Long> occurrences = compter(identifiants);

        assertThat(identifiants).as("exactement k repas").hasSize(probleme.nombreRepas());
        assertThat(occurrences.values()).as("un plat au plus deux fois").allMatch(n -> n <= 2);
        assertThat(occurrences.values().stream().filter(n -> n == 2).count()).as("plafond de répétitions")
                .isLessThanOrEqualTo(probleme.plafondRepetitions());
        assertThat(identifiants.subList(0, nombreAventure)).as("repas aventure imposés, en tête")
                .isEqualTo(probleme.repasAventure().stream().map(RecetteCandidate::id).toList());
        assertThat(proposition.repas().subList(nombreAventure, identifiants.size()))
                .as("les autres repas sont des candidates")
                .allMatch(r -> !r.aventure() && probleme.candidates().contains(r.candidate()));
        assertThat(proposition.score()).as("score = utilité − μ × restes")
                .isCloseTo(proposition.utiliteTotale() - probleme.penaliteRestes() * proposition.restes(),
                        within(PRECISION));
    }

    private PropositionMenu composer(List<RecetteCandidate> candidates, List<RecetteCandidate> aventure,
                                     int nombreRepas, double penalite) {
        return composeur().composer(new ProblemeComposition(candidates, aventure, nombreRepas, PORTIONS, penalite));
    }

    private static List<RecetteCandidate> quatreRecettesQuiEntamentChacuneUnDemiPaquet() {
        List<RecetteCandidate> recettes = new ArrayList<>();
        for (int i = 1; i <= 4; i++) {
            recettes.add(recette(i, "Recette " + i).avec(ingredient(i, "Ingrédient " + i, 500), 250).notee(0.9));
        }
        return recettes;
    }

    static Map<Long, Long> compter(List<Long> identifiants) {
        return identifiants.stream().collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
    }
}
