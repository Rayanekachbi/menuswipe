package fr.miage.menuswipe.menu.adapter.out.preferences;

import static org.assertj.core.api.Assertions.assertThat;

import fr.miage.menuswipe.catalogue.application.port.in.ConsulterCatalogue;
import fr.miage.menuswipe.catalogue.domain.Recette;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;

class PreferencesProvisoiresTest {

    private static final long UTILISATEUR = 1;
    private static final List<Long> CATALOGUE_DEMO = LongStream.rangeClosed(1, 33).boxed().toList();

    private final PreferencesProvisoires preferences = new PreferencesProvisoires(new ConsulterCatalogue() {
        @Override
        public List<Recette> recettes(Collection<Long> identifiants) {
            return List.of();
        }

        @Override
        public List<Long> identifiantsRecettes() {
            return CATALOGUE_DEMO;
        }
    });

    @Test
    void lesDernieresRecettesDuCatalogueSontJamaisSwipeesLesAutresAimees() {
        assertThat(preferences.recettesAimees(UTILISATEUR)).isEqualTo(CATALOGUE_DEMO.subList(0, 25));
        assertThat(preferences.recettesJamaisSwipees(UTILISATEUR)).isEqualTo(CATALOGUE_DEMO.subList(25, 33));
    }

    @Test
    void utilitesDansZeroUnEtToujoursLesMemes() {
        Map<Long, Double> utilites = preferences.utilites(UTILISATEUR, CATALOGUE_DEMO);

        assertThat(utilites).hasSize(33);
        assertThat(utilites.values()).allMatch(u -> u >= 0 && u < 1);
        assertThat(preferences.utilites(UTILISATEUR, CATALOGUE_DEMO)).isEqualTo(utilites);
    }
}
