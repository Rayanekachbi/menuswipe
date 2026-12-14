package fr.miage.menuswipe.importation.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.miage.menuswipe.importation.adapter.out.laya.EtiqueteurLaya;
import fr.miage.menuswipe.importation.application.port.out.EtiqueteurRecette;
import fr.miage.menuswipe.importation.domain.etiquetage.RecetteAEtiqueter;
import fr.miage.menuswipe.importation.domain.etiquetage.ReglesEtiquetage;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Le choix de la stratégie d'étiquetage par la propriété etiquetage.methode. */
class ImportationConfigurationTest {

    private final ImportationConfiguration configuration = new ImportationConfiguration();

    private EtiqueteurRecette etiqueteur(String methode) {
        return configuration.etiqueteurRecette(methode, URI.create("http://localhost:1"), "", "multilingual", 0.6,
                Duration.ofSeconds(1));
    }

    @Test
    void lesReglesEtiquettentSansAppelerLaya() {
        RecetteAEtiqueter salade = new RecetteAEtiqueter("Salade", List.of("Laitue", "Tomate"));

        assertThat(etiqueteur(" Regles ").etiqueter(salade)).isEqualTo(ReglesEtiquetage.etiqueter(salade));
    }

    @Test
    void layaSeChoisitParLaMemePropriete() {
        assertThat(etiqueteur("laya")).isInstanceOf(EtiqueteurLaya.class);
    }

    @Test
    void uneMethodeInconnueEmpecheLeDemarrage() {
        assertThatThrownBy(() -> etiqueteur("hasard"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("hasard");
    }
}
