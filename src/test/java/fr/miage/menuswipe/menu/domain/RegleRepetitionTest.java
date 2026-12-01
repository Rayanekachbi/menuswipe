package fr.miage.menuswipe.menu.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class RegleRepetitionTest {

    @ParameterizedTest(name = "k = {0} : {1} plat(s) répété(s) au plus")
    @CsvSource({"1, 0", "3, 0", "4, 1", "7, 1", "8, 2", "12, 2", "13, 3", "14, 3"})
    void plafondFixeParLeNombreDeRepasAuxBornesDeChaqueTranche(int nombreRepas, int plafond) {
        assertThat(RegleRepetition.plafondPlatsRepetes(nombreRepas)).isEqualTo(plafond);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 15})
    void plafondRefusePourUnNombreDeRepasHorsBornes(int nombreRepas) {
        assertThatThrownBy(() -> RegleRepetition.plafondPlatsRepetes(nombreRepas))
                .isInstanceOf(RegleMenuEnfreinteException.class);
    }

    @Test
    void menuSansRepetitionAccepte() {
        assertThatCode(() -> RegleRepetition.verifier(List.of(1L, 2L, 3L))).doesNotThrowAnyException();
    }

    @Test
    void unDoublonAccepteAPartirDeQuatreRepas() {
        assertThatCode(() -> RegleRepetition.verifier(List.of(1L, 1L, 2L, 3L))).doesNotThrowAnyException();
    }

    @Test
    void doublonRefuseEnDessousDeQuatreRepas() {
        assertThatThrownBy(() -> RegleRepetition.verifier(List.of(1L, 1L, 2L)))
                .isInstanceOf(RegleMenuEnfreinteException.class)
                .hasMessageContaining("autorise 0 plat(s) répété(s)");
    }

    @Test
    void unPlatNApparaitJamaisTroisFois() {
        assertThatThrownBy(() -> RegleRepetition.verifier(List.of(1L, 1L, 1L, 2L, 3L, 4L, 5L, 6L)))
                .isInstanceOf(RegleMenuEnfreinteException.class)
                .hasMessageContaining("apparaît 3 fois");
    }

    @Test
    void troisPlatsRepetesRefusesPourHuitRepas() {
        assertThatThrownBy(() -> RegleRepetition.verifier(List.of(1L, 1L, 2L, 2L, 3L, 3L, 4L, 5L)))
                .isInstanceOf(RegleMenuEnfreinteException.class);
    }

    @Test
    void plafondAtteintAccepteSurUnMenuDeQuatorzeRepas() {
        List<Long> menu = List.of(1L, 1L, 2L, 2L, 3L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L);

        assertThatCode(() -> RegleRepetition.verifier(menu)).doesNotThrowAnyException();
    }
}
