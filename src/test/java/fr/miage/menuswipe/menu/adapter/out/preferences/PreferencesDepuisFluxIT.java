package fr.miage.menuswipe.menu.adapter.out.preferences;

import fr.miage.menuswipe.flux.application.port.in.EnregistrerReaction;
import fr.miage.menuswipe.flux.application.port.in.ProposerRecette;
import fr.miage.menuswipe.flux.domain.model.TypeReaction;
import fr.miage.menuswipe.menu.application.port.in.GenererMenu;
import fr.miage.menuswipe.menu.application.port.out.PreferencesUtilisateur;
import fr.miage.menuswipe.menu.domain.ParametresGeneration;
import fr.miage.menuswipe.menu.domain.PasAssezDeRecettesAimeesException;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:liaison_flux_menu;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH"
})
class PreferencesDepuisFluxIT {

    @Autowired
    private ProposerRecette propositions;

    @Autowired
    private EnregistrerReaction reactions;

    @Autowired
    private PreferencesUtilisateur preferences;

    @Autowired
    private GenererMenu menus;

    @Autowired
    private JdbcTemplate sql;

    @BeforeEach
    void preparer() {
        sql.update("""
                insert into utilisateur (id, nom, nb_personnes)
                values (6201, 'Liaison A', 2)
                """);

        sql.update("""
                insert into utilisateur (id, nom, nb_personnes)
                values (6202, 'Liaison B', 2)
                """);

        sql.update("""
                insert into ingredient (id, nom, unite)
                values (6301, 'Ingredient liaison', 'G')
                """);

        for (long id = 6401; id <= 6420; id++) {
            sql.update("""
                    insert into recette (id, nom, portions, source)
                    values (?, ?, 2, 'TEST')
                    """, id, "Recette liaison " + id);

            sql.update("""
                    insert into recette_ingredient
                    (recette_id, ingredient_id, quantite)
                    values (?, 6301, 100)
                    """, id);
        }
    }

    @AfterEach
    void nettoyer() {
        sql.update("""
                delete from reaction where proposition_id in (
                    select id from proposition
                    where utilisateur_id in (6201, 6202)
                )
                """);

        sql.update("""
                delete from etat_apprentissage
                where utilisateur_id in (6201, 6202)
                """);

        sql.update("""
                delete from proposition
                where utilisateur_id in (6201, 6202)
                """);

        sql.update("""
                delete from recette_ingredient
                where recette_id between 6401 and 6420
                """);

        sql.update("""
                delete from recette
                where id between 6401 and 6420
                """);

        sql.update("delete from ingredient where id = 6301");

        sql.update("""
                delete from utilisateur
                where id in (6201, 6202)
                """);
    }

    @Test
    void lesPreferencesSuiventLesReactionsEtRestentPropresAChaqueUtilisateur() {
        assertTrue(preferences.recettesAimees(6201).isEmpty());
        assertEquals(20, preferences.recettesJamaisSwipees(6201).size());

        var proposition = propositions.proposer("6201").orElseThrow();
        long recette = Long.parseLong(proposition.recetteId());

        assertFalse(
                preferences.recettesJamaisSwipees(6201).contains(recette)
        );

        reactions.enregistrer(
                "6201",
                proposition.propositionId(),
                TypeReaction.AIME
        );

        assertEquals(
                List.of(recette),
                preferences.recettesAimees(6201)
        );

        var suivante = propositions.proposer("6201").orElseThrow();

        reactions.enregistrer(
                "6201",
                suivante.propositionId(),
                TypeReaction.PASSE
        );

        assertEquals(
                List.of(recette),
                preferences.recettesAimees(6201)
        );

        assertTrue(preferences.recettesAimees(6202).isEmpty());
        assertEquals(20, preferences.recettesJamaisSwipees(6202).size());

        Long revision = sql.queryForObject(
                """
                select revision from etat_apprentissage
                where utilisateur_id = 6201
                """,
                Long.class
        );

        double utilite = preferences.utilites(
                6201,
                List.of(recette)
        ).get(recette);

        assertTrue(utilite > 0 && utilite <= 1);

        assertEquals(
                revision,
                sql.queryForObject(
                        """
                        select revision from etat_apprentissage
                        where utilisateur_id = 6201
                        """,
                        Long.class
                )
        );
    }

    @Test
    void quinzeVraisAimePermettentDeGenererUnMenuAvecLesRecettesAimees() {
        aimer(14);

        var erreur = assertThrows(
                PasAssezDeRecettesAimeesException.class,
                () -> menus.generer(
                        6201,
                        new ParametresGeneration(3, 2, 0)
                )
        );

        assertEquals(14, erreur.nombreAimees());

        aimer(1);

        var menu = menus.generer(
                6201,
                new ParametresGeneration(3, 2, 0)
        );

        assertEquals(3, menu.repas().size());

        assertTrue(
                preferences.recettesAimees(6201)
                        .containsAll(menu.identifiantsRecettes())
        );
    }

    @Test
    void laventureUtiliseUneRecetteJamaisPresentee() {
        aimer(15);

        var presenteeSansReponse =
                propositions.proposer("6201").orElseThrow();

        var jamaisPresentees = preferences.recettesJamaisSwipees(6201);

        assertFalse(
                jamaisPresentees.contains(
                        Long.parseLong(presenteeSansReponse.recetteId())
                )
        );

        var menu = menus.generer(
                6201,
                new ParametresGeneration(3, 2, 1)
        );

        assertEquals(
                1L,
                menu.identifiantsRecettes().stream()
                        .filter(jamaisPresentees::contains)
                        .count()
        );

        assertFalse(
                menu.identifiantsRecettes().contains(
                        Long.parseLong(presenteeSansReponse.recetteId())
                )
        );
    }

    private void aimer(int nombre) {
        for (int i = 0; i < nombre; i++) {
            var proposition = propositions.proposer("6201").orElseThrow();

            reactions.enregistrer(
                    "6201",
                    proposition.propositionId(),
                    TypeReaction.AIME
            );
        }
    }
}