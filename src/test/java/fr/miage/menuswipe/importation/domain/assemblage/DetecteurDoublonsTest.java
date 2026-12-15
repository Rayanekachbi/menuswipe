package fr.miage.menuswipe.importation.domain.assemblage;

import static org.assertj.core.api.Assertions.assertThat;

import fr.miage.menuswipe.catalogue.domain.CompositionRecette;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class DetecteurDoublonsTest {

    private final DetecteurDoublons doublons = new DetecteurDoublons(
            List.of(new CompositionRecette(1, "Quiche lorraine", Set.of(1L, 2L, 3L))));

    @Test
    void memeNomNormaliseEtMemesIngredientsEstUnDoublon() {
        assertThat(doublons.estDoublon("QUICHE LORRAINE", Set.of(3L, 2L, 1L))).isTrue();
    }

    @Test
    void desIngredientsDifferentsOuUnAutreNomNeSontPasDesDoublons() {
        assertThat(doublons.estDoublon("Quiche lorraine", Set.of(1L, 2L))).isFalse();
        assertThat(doublons.estDoublon("Quiche aux poireaux", Set.of(1L, 2L, 3L))).isFalse();
    }

    @Test
    void uneRecetteImporteeDevientUneReference() {
        doublons.ajouter("Gratin dauphinois", Set.of(4L, 5L));

        assertThat(doublons.estDoublon("Gratin dauphinois", Set.of(5L, 4L))).isTrue();
    }
}
