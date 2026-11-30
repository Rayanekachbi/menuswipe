package fr.miage.menuswipe.menu.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;

class EchantillonnageTest {

    private static final List<Long> POPULATION = LongStream.rangeClosed(1, 25).boxed().toList();

    @Test
    void tireLeNombreDemandeDElementsDistinctsDeLaPopulation() {
        List<Long> tirage = Echantillonnage.tirerSansRemise(POPULATION, 20, new Random(1));

        assertThat(tirage).hasSize(20).doesNotHaveDuplicates();
        assertThat(POPULATION).containsAll(tirage);
    }

    @Test
    void memeGraineMemeTirage() {
        assertThat(Echantillonnage.tirerSansRemise(POPULATION, 20, new Random(7)))
                .isEqualTo(Echantillonnage.tirerSansRemise(POPULATION, 20, new Random(7)));
    }

    @Test
    void tirerToutLaPopulationLaRenvoieEntiere() {
        assertThat(Echantillonnage.tirerSansRemise(POPULATION, POPULATION.size(), new Random(1)))
                .containsExactlyInAnyOrderElementsOf(POPULATION);
    }

    @Test
    void laPopulationNEstPasModifiee() {
        List<Long> population = new ArrayList<>(POPULATION);

        Echantillonnage.tirerSansRemise(population, 10, new Random(1));

        assertThat(population).isEqualTo(POPULATION);
    }

    @Test
    void tailleImpossibleRefusee() {
        assertThatThrownBy(() -> Echantillonnage.tirerSansRemise(POPULATION, 26, new Random(1)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Echantillonnage.tirerSansRemise(POPULATION, -1, new Random(1)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    /** Uniformité : en tirant 2 éléments sur 5, chacun doit sortir dans 2/5 des tirages. */
    @Test
    void chaqueElementALaMemeProbabiliteDEtreTire() {
        List<Integer> population = List.of(1, 2, 3, 4, 5);
        int nombreTirages = 50_000;
        Random alea = new Random(42);
        Map<Integer, Integer> sorties = new HashMap<>();

        for (int i = 0; i < nombreTirages; i++) {
            Echantillonnage.tirerSansRemise(population, 2, alea).forEach(e -> sorties.merge(e, 1, Integer::sum));
        }

        population.forEach(element -> assertThat((double) sorties.get(element) / nombreTirages)
                .isCloseTo(0.4, within(0.01)));
    }
}
