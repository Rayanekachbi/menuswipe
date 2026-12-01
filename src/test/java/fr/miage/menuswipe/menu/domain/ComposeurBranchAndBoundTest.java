package fr.miage.menuswipe.menu.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.time.Duration;
import java.util.Random;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ComposeurBranchAndBoundTest extends ComposeurMenuContratTest {

    private final ComposeurMenu branchAndBound = new ComposeurBranchAndBound();
    private final ComposeurMenu exhaustif = new ComposeurExhaustif();

    @Override
    protected ComposeurMenu composeur() {
        return branchAndBound;
    }

    /**
     * Critère d'acceptation : la borne n'élague jamais une branche qui contenait le meilleur menu.
     * On compare les scores, pas les menus : deux menus différents peuvent avoir le même score.
     */
    @Test
    void memeScoreQueLaRechercheExhaustive() {
        GenerateurDeProblemes generateur = new GenerateurDeProblemes(new Random(2026));
        for (int essai = 0; essai < 500; essai++) {
            ProblemeComposition probleme = generateur.petitProblemeAuHasard();

            assertThat(branchAndBound.composer(probleme).score())
                    .as("essai %d : %s", essai, probleme)
                    .isCloseTo(exhaustif.composer(probleme).score(), within(PRECISION));
        }
    }

    /** Problèmes de la taille réelle (jusqu'à 20 candidates et 14 repas), hors de portée de l'exhaustif. */
    @Test
    void invariantsRespectesSurDeGrandsProblemes() {
        GenerateurDeProblemes generateur = new GenerateurDeProblemes(new Random(7));
        for (int essai = 0; essai < 100; essai++) {
            ProblemeComposition probleme = generateur.grandProblemeAuHasard();

            verifierInvariants(probleme, branchAndBound.composer(probleme));
        }
    }

    /** Taille maximale d'une génération (fiche, section Complexité) : 20 candidates, 14 repas, 2 aventure. */
    @Test
    void casLePlusGrandRepondEnMoinsDUneSeconde() {
        ProblemeComposition probleme = new GenerateurDeProblemes(new Random(2026)).probleme(20, 14, 2);

        PropositionMenu proposition = Assertions.assertTimeoutPreemptively(Duration.ofSeconds(1),
                () -> branchAndBound.composer(probleme));

        assertThat(proposition.repas()).hasSize(14);
    }
}
