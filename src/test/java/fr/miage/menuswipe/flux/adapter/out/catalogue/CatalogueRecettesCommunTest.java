package fr.miage.menuswipe.flux.adapter.out.catalogue;

import fr.miage.menuswipe.catalogue.application.port.in.ConsulterCatalogueFlux;
import fr.miage.menuswipe.catalogue.application.port.in.ConsulterCatalogueFlux.FicheRecette;
import fr.miage.menuswipe.flux.domain.model.RecetteCatalogue;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CatalogueRecettesCommunTest {

    private CatalogueRecettesCommun adapter(
            List<Long> ingredients,
            List<FicheRecette> recettes
    ) {
        return new CatalogueRecettesCommun(new ConsulterCatalogueFlux() {
            @Override
            public List<Long> identifiantsIngredientsOrdonnes() {
                return ingredients;
            }

            @Override
            public List<FicheRecette> fichesRecettes() {
                return recettes;
            }

            @Override
            public Optional<FicheRecette> ficheRecette(long id) {
                return recettes.stream().filter(fiche -> fiche.id() == id).findFirst();
            }
        });
    }

    @Test
    void conserveLOrdreNumeriqueDuDictionnaire() {
        var catalogue = adapter(List.of(2L, 10L, 100L), List.of());

        assertEquals(
                List.of("2", "10", "100"),
                catalogue.listerIngredientIdsOrdonnes()
        );
    }

    @Test
    void conserveToutesLesDonneesDeLaRecette() {
        var fiche = new FicheRecette(
                7, "Soupe", 2, "TEST",
                "https://example.org/soupe",
                Set.of(2L, 10L)
        );

        var catalogue = adapter(List.of(2L, 10L), List.of(fiche));

        assertEquals(
                List.of(new RecetteCatalogue(
                        "7", "Soupe", 2, "TEST",
                        "https://example.org/soupe",
                        Set.of("2", "10")
                )),
                catalogue.listerRecettes()
        );
    }

    @Test
    void accepteUnCatalogueVide() {
        var catalogue = adapter(List.of(), List.of());

        assertTrue(catalogue.listerRecettes().isEmpty());
        assertTrue(catalogue.listerIngredientIdsOrdonnes().isEmpty());
    }

    @Test
    void conserveLaRecetteSansIngredientsPourLeFiltrageParLeService() {
        var fiche = new FicheRecette(
                8, "A completer", 1, "TEST", null, Set.of()
        );

        var recette = adapter(List.of(), List.of(fiche))
                .listerRecettes().get(0);

        assertTrue(recette.ingredientIds().isEmpty());
        assertNull(recette.url());
    }
}