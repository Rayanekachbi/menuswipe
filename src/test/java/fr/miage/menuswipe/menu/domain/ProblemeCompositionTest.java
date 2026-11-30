package fr.miage.menuswipe.menu.domain;

import static fr.miage.menuswipe.menu.domain.ExempleFiche.CARBONARA;
import static fr.miage.menuswipe.menu.domain.ExempleFiche.CURRY;
import static fr.miage.menuswipe.menu.domain.ExempleFiche.GRATIN;
import static fr.miage.menuswipe.menu.domain.ExempleFiche.PENALITE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ProblemeCompositionTest {

    @Test
    void placesLibresAutourDesRepasAventure() {
        ProblemeComposition probleme = new ProblemeComposition(List.of(CARBONARA, GRATIN), List.of(CURRY), 3, 2,
                PENALITE);

        assertThat(probleme.placesLibres()).isEqualTo(2);
    }

    @Test
    void realisableGraceAuxDoublons() {
        // 4 repas, plafond 1 : 3 candidates suffisent (l'une sera doublée)
        assertThatCode(() -> new ProblemeComposition(List.of(CARBONARA, CURRY, GRATIN), List.of(), 4, 2, PENALITE))
                .doesNotThrowAnyException();
    }

    @Test
    void pasAssezDeCandidatesPourRemplirLeMenu() {
        assertThatThrownBy(() -> new ProblemeComposition(List.of(CARBONARA, CURRY), List.of(), 4, 2, PENALITE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Pas assez de candidates");
    }

    @Test
    void uneRecetteNeFigureQuUneFoisParmiLesCandidates() {
        assertThatThrownBy(() -> new ProblemeComposition(List.of(CARBONARA, CARBONARA), List.of(), 2, 2, PENALITE))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void uneRecetteNePeutEtreACandidateEtAventure() {
        assertThatThrownBy(() -> new ProblemeComposition(List.of(CARBONARA, GRATIN), List.of(CARBONARA), 2, 2,
                PENALITE))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void pasPlusDeRepasAventureQueDeRepas() {
        assertThatThrownBy(() -> new ProblemeComposition(List.of(), List.of(CARBONARA, GRATIN), 1, 2, PENALITE))
                .isInstanceOf(RegleMenuEnfreinteException.class);
    }

    @ParameterizedTest
    @ValueSource(doubles = {-0.1, Double.NaN, Double.POSITIVE_INFINITY})
    void penaliteDesRestesPositiveEtFinie(double penalite) {
        assertThatThrownBy(() -> new ProblemeComposition(List.of(CARBONARA), List.of(), 1, 2, penalite))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
