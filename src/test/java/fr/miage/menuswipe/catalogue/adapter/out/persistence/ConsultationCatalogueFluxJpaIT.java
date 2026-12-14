package fr.miage.menuswipe.catalogue.adapter.out.persistence;

import fr.miage.menuswipe.catalogue.application.port.in.ConsulterCatalogueFlux.FicheRecette;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(ConsultationCatalogueFluxJpa.class)
class ConsultationCatalogueFluxJpaIT {

    @Autowired
    private ConsultationCatalogueFluxJpa catalogue;

    @Autowired
    private TestEntityManager entites;

    @Test
    void litTousLesIngredientsDansLOrdreNumeriqueMemeSansRecette() {
        sql("insert into ingredient (id, nom, unite) "
                + "values (100, 'Sel test', 'G')");
        sql("insert into ingredient (id, nom, unite) "
                + "values (2, 'Tomate test', 'G')");
        sql("insert into ingredient (id, nom, unite) "
                + "values (10, 'Carotte test', 'G')");

        assertEquals(
                List.of(2L, 10L, 100L),
                catalogue.identifiantsIngredientsOrdonnes()
        );
    }

    @Test
    void litLaSourceLUrlEtLesIngredientsSansDupliquerLesRecettes() {
        sql("insert into ingredient (id, nom, unite) "
                + "values (2, 'Tomate test', 'G')");
        sql("insert into ingredient (id, nom, unite) "
                + "values (10, 'Carotte test', 'G')");

        sql("insert into recette (id, nom, portions, source, url) "
                + "values (7, 'Soupe test', 2, 'TEST', "
                + "'https://example.org/soupe')");
        sql("insert into recette (id, nom, portions, source) "
                + "values (8, 'Vide test', 1, 'TEST')");

        sql("insert into recette_ingredient "
                + "(recette_id, ingredient_id, quantite) values (7, 2, 100)");
        sql("insert into recette_ingredient "
                + "(recette_id, ingredient_id, quantite) values (7, 10, 200)");

        assertEquals(
                List.of(
                        new FicheRecette(
                                7, "Soupe test", 2, "TEST",
                                "https://example.org/soupe", Set.of(2L, 10L)
                        ),
                        new FicheRecette(
                                8, "Vide test", 1, "TEST", null, Set.of()
                        )
                ),
                catalogue.fichesRecettes()
        );
    }

    @Test
    void neProposeQueLesRecettesActivesMaisRetrouveToutesLesFiches() {
        sql("insert into ingredient (id, nom, unite) "
                + "values (2, 'Tomate test', 'G')");
        sql("insert into recette (id, nom, portions, source) "
                + "values (7, 'Importée test', 2, 'Marmiton')");
        sql("insert into recette (id, nom, portions, source, active) "
                + "values (8, 'Démo test', 1, 'DEMO', false)");
        sql("insert into recette_ingredient "
                + "(recette_id, ingredient_id, quantite) values (8, 2, 100)");

        assertEquals(
                List.of(7L),
                catalogue.fichesRecettes().stream()
                        .map(FicheRecette::id)
                        .toList()
        );
        // F4 : une proposition déjà faite sur une recette mise de côté reste affichable
        assertEquals(
                Optional.of(new FicheRecette(
                        8, "Démo test", 1, "DEMO", null, Set.of(2L)
                )),
                catalogue.ficheRecette(8)
        );
        assertTrue(catalogue.ficheRecette(999).isEmpty());
    }

    @Test
    void accepteUneBaseSansRecettesNiIngredients() {
        assertTrue(catalogue.identifiantsIngredientsOrdonnes().isEmpty());
        assertTrue(catalogue.fichesRecettes().isEmpty());
    }

    private void sql(String instruction) {
        entites.getEntityManager()
                .createNativeQuery(instruction)
                .executeUpdate();
    }
}