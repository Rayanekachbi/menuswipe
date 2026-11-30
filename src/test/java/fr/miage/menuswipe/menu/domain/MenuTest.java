package fr.miage.menuswipe.menu.domain;

import static fr.miage.menuswipe.menu.domain.ExempleFiche.CARBONARA;
import static fr.miage.menuswipe.menu.domain.ExempleFiche.GRATIN;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;

class MenuTest {

    private static final Instant VALIDE_LE = Instant.parse("2026-11-30T12:00:00Z");

    @Test
    void menuValideConstruit() {
        Menu menu = new Menu(List.of(1L, 1L, 2L, 3L), 2, VALIDE_LE);

        assertThat(menu.recettes()).containsExactly(1L, 1L, 2L, 3L);
    }

    @Test
    void menuVideRefuse() {
        assertThatThrownBy(() -> new Menu(List.of(), 2, VALIDE_LE)).isInstanceOf(RegleMenuEnfreinteException.class);
    }

    @Test
    void plusDeQuatorzeRepasRefuse() {
        List<Long> quinzeRepas = LongStream.rangeClosed(1, 15).boxed().toList();

        assertThatThrownBy(() -> new Menu(quinzeRepas, 2, VALIDE_LE)).isInstanceOf(RegleMenuEnfreinteException.class);
    }

    @Test
    void auMoinsUnePersonne() {
        assertThatThrownBy(() -> new Menu(List.of(1L), 0, VALIDE_LE)).isInstanceOf(RegleMenuEnfreinteException.class);
    }

    @Test
    void regleDeRepetitionAppliqueeALEnregistrement() {
        assertThatThrownBy(() -> new Menu(List.of(1L, 1L, 2L), 2, VALIDE_LE))
                .isInstanceOf(RegleMenuEnfreinteException.class);
    }

    @Test
    void leMenuNeChangePasSiLaListeDOrigineChange() {
        List<Long> recettes = new ArrayList<>(List.of(1L, 2L));
        Menu menu = new Menu(recettes, 2, VALIDE_LE);

        recettes.add(3L);

        assertThat(menu.recettes()).containsExactly(1L, 2L);
    }

    @Test
    void laListeDeCoursesUtiliseLeNombreDePersonnesDuMenu() {
        Menu menu = new Menu(List.of(CARBONARA.id(), GRATIN.id()), 2, VALIDE_LE);
        MenuDetaille detaille = new MenuDetaille(menu, List.of(CARBONARA.recette(), GRATIN.recette()));

        assertThat(detaille.listeCourses().nombrePersonnes()).isEqualTo(2);
        assertThat(detaille.listeCourses().lignes())
                .filteredOn(l -> l.ingredient().nom().equals("Pâtes"))
                .extracting(LigneCourses::quantite)
                .containsExactly(400L);
    }

    @Test
    void lesRepasDetaillesCorrespondentAuxRecettesDuMenu() {
        Menu menu = new Menu(List.of(CARBONARA.id()), 2, VALIDE_LE);

        assertThatThrownBy(() -> new MenuDetaille(menu, List.of(GRATIN.recette())))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
