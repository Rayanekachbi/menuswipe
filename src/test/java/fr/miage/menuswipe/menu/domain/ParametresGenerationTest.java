package fr.miage.menuswipe.menu.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ParametresGenerationTest {

    @ParameterizedTest
    @ValueSource(ints = {1, 14})
    void nombreDeRepasAuxBornesAccepte(int nombreRepas) {
        assertThatCode(() -> new ParametresGeneration(nombreRepas, 1, 0)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 15, -1})
    void nombreDeRepasHorsBornesRefuse(int nombreRepas) {
        assertThatThrownBy(() -> new ParametresGeneration(nombreRepas, 1, 0))
                .isInstanceOf(RegleMenuEnfreinteException.class);
    }

    @Test
    void auMoinsUnePersonne() {
        assertThatThrownBy(() -> new ParametresGeneration(3, 0, 0))
                .isInstanceOf(RegleMenuEnfreinteException.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 3})
    void nombreDeRepasAventureEntreZeroEtDeux(int nombreRepasAventure) {
        assertThatThrownBy(() -> new ParametresGeneration(5, 2, nombreRepasAventure))
                .isInstanceOf(RegleMenuEnfreinteException.class);
    }

    @Test
    void pasPlusDeRepasAventureQueDeRepas() {
        assertThatThrownBy(() -> new ParametresGeneration(1, 2, 2))
                .isInstanceOf(RegleMenuEnfreinteException.class);
    }

    @Test
    void menuEntierementAventureAccepte() {
        assertThatCode(() -> new ParametresGeneration(2, 2, 2)).doesNotThrowAnyException();
    }
}
