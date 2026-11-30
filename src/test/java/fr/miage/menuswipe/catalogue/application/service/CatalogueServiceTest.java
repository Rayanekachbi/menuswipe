package fr.miage.menuswipe.catalogue.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import fr.miage.menuswipe.catalogue.application.port.out.CatalogueRepository;
import fr.miage.menuswipe.catalogue.domain.Recette;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.junit.jupiter.api.Test;

class CatalogueServiceTest {

    /** Faux stockage qui retient les identifiants demandés. */
    private static final class FauxCatalogue implements CatalogueRepository {

        private final List<Collection<Long>> demandes = new ArrayList<>();

        @Override
        public List<Recette> trouverRecettes(Collection<Long> identifiants) {
            demandes.add(identifiants);
            return identifiants.stream().map(id -> new Recette(id, "Recette " + id, 2, List.of())).toList();
        }

        @Override
        public List<Long> identifiantsRecettes() {
            return List.of(1L, 2L);
        }
    }

    private final FauxCatalogue stockage = new FauxCatalogue();
    private final CatalogueService service = new CatalogueService(stockage);

    @Test
    void aucuneRequetePourUneListeVide() {
        assertThat(service.recettes(List.of())).isEmpty();
        assertThat(stockage.demandes).isEmpty();
    }

    @Test
    void chaqueRecetteNEstDemandeeQuUneFois() {
        service.recettes(List.of(1L, 1L, 2L));

        assertThat(stockage.demandes.get(0)).containsExactlyInAnyOrder(1L, 2L);
    }

    @Test
    void identifiantsRelayesDuStockage() {
        assertThat(service.identifiantsRecettes()).containsExactly(1L, 2L);
    }
}
