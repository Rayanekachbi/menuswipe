package fr.miage.menuswipe.menu.domain;

import static fr.miage.menuswipe.menu.domain.ExempleFiche.CARBONARA;
import static fr.miage.menuswipe.menu.domain.ExempleFiche.CURRY;
import static fr.miage.menuswipe.menu.domain.ExempleFiche.PENALITE;
import static fr.miage.menuswipe.menu.domain.ExempleFiche.PORTIONS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PropositionMenuTest {

    @Test
    void repasAventureEnTeteEtSignales() {
        PropositionMenu proposition = PropositionMenu.evaluer(List.of(CURRY), List.of(CARBONARA), PORTIONS, PENALITE);

        assertThat(proposition.repas()).extracting(r -> r.candidate().id(), RepasPropose::aventure)
                .containsExactly(tuple(CURRY.id(), true), tuple(CARBONARA.id(), false));
    }

    @Test
    void scoreEgalUtiliteMoinsPenaliteFoisRestes() {
        PropositionMenu proposition = PropositionMenu.evaluer(List.of(), List.of(CARBONARA, CURRY), PORTIONS, PENALITE);

        assertThat(proposition.utiliteTotale()).isCloseTo(1.55, within(1e-12));
        assertThat(proposition.restes()).isCloseTo(0.9, within(1e-12));
        assertThat(proposition.score()).isCloseTo(1.235, within(1e-12));
    }

    @Test
    void unePropositionContientAuMoinsUnRepas() {
        assertThatThrownBy(() -> PropositionMenu.evaluer(List.of(), List.of(), PORTIONS, PENALITE))
                .isInstanceOf(RegleMenuEnfreinteException.class);
    }

    @ParameterizedTest
    @ValueSource(doubles = {-0.01, 1.01, Double.NaN})
    void utiliteHorsDeZeroUnRefusee(double utilite) {
        assertThatThrownBy(() -> new RecetteCandidate(CARBONARA.recette(), utilite))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(doubles = {0, 1})
    void utiliteAuxBornesAcceptee(double utilite) {
        assertThat(new RecetteCandidate(CARBONARA.recette(), utilite).utilite()).isEqualTo(utilite);
    }
}
