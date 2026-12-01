package fr.miage.menuswipe.flux.config;

import fr.miage.menuswipe.flux.application.port.in.*;
import fr.miage.menuswipe.flux.application.port.out.DepotEtatsApprentissage;
import fr.miage.menuswipe.flux.application.port.out.GenerateurIdentifiantsPropositions;
import fr.miage.menuswipe.flux.domain.model.TypeReaction;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:flux_assemblage;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH"
})
class FluxConfigurationIT {

    @Autowired
    private ProposerRecette propositions;

    @Autowired
    private EnregistrerReaction reactions;

    @Autowired
    private ConsulterPreferencesRecettes preferences;

    @Autowired
    private DepotEtatsApprentissage etats;

    @Autowired
    private GenerateurIdentifiantsPropositions identifiants;

    @Autowired
    private JdbcTemplate sql;

    @BeforeEach
    void preparer() {
        sql.update("""
                insert into utilisateur (id, nom, nb_personnes)
                values (9201, 'Flux', 2)
                """);

        sql.update("""
                insert into ingredient (id, nom, unite)
                values (9301, 'Ingredient flux', 'G')
                """);

        for (long id : new long[]{9401, 9402}) {
            sql.update("""
                    insert into recette (id, nom, portions, source)
                    values (?, ?, 2, 'TEST')
                    """, id, "Recette flux " + id);

            sql.update("""
                    insert into recette_ingredient
                    (recette_id, ingredient_id, quantite)
                    values (?, 9301, 100)
                    """, id);
        }
    }

    @AfterEach
    void nettoyer() {
        sql.update("""
                delete from reaction
                where proposition_id in (
                    select id from proposition
                    where utilisateur_id = 9201
                )
                """);

        sql.update("""
                delete from etat_apprentissage
                where utilisateur_id = 9201
                """);

        sql.update("""
                delete from proposition
                where utilisateur_id = 9201
                """);

        sql.update("""
                delete from recette_ingredient
                where recette_id in (9401, 9402)
                """);

        sql.update("delete from recette where id in (9401, 9402)");
        sql.update("delete from ingredient where id = 9301");
        sql.update("delete from utilisateur where id = 9201");
    }

    @Test
    void proposerEnregistreLeVecteurSansApprendre() {
        var proposition = propositions.proposer("9201").orElseThrow();

        assertTrue(Long.parseLong(proposition.propositionId()) > 0);
        assertEquals(3, proposition.caracteristiques().dimension());
        assertTrue(etats.trouverParUtilisateurId("9201").isEmpty());

        assertFalse(
                preferences.trouverRecettesJamaisPresentees("9201")
                        .contains(proposition.recetteId())
        );

        assertEquals(
                1L,
                sql.queryForObject(
                        """
                        select count(*) from proposition
                        where utilisateur_id = 9201
                        """,
                        Long.class
                )
        );
    }

    @Test
    void uneReactionApprendEtLaPropositionSuivanteRespecteLExclusion() {
        var premiere = propositions.proposer("9201").orElseThrow();

        var reaction = reactions.enregistrer(
                "9201",
                premiere.propositionId(),
                TypeReaction.AIME
        );

        assertEquals(
                reaction,
                reactions.enregistrer(
                        "9201",
                        premiere.propositionId(),
                        TypeReaction.AIME
                )
        );

        assertEquals(
                1.0,
                etats.trouverParUtilisateurId("9201")
                        .orElseThrow()
                        .coefficientB(0)
        );

        assertEquals(
                Set.of(premiere.recetteId()),
                preferences.trouverRecettesAimees("9201")
        );

        double utilite = preferences.estimerUtilites(
                "9201",
                List.of(premiere.recetteId())
        ).get(premiere.recetteId());

        assertTrue(utilite > 0 && utilite <= 1);

        var suivante = propositions.proposer("9201").orElseThrow();

        assertNotEquals(
                premiere.propositionId(),
                suivante.propositionId()
        );

        assertNotEquals(
                premiere.recetteId(),
                suivante.recetteId()
        );

        reactions.enregistrer(
                "9201",
                suivante.propositionId(),
                TypeReaction.PASSE
        );

        assertTrue(propositions.proposer("9201").isEmpty());
    }

    @Test
    void lesIdentifiantsSontDistinctsEntreAppelsConcurrents()
            throws Exception {
        var pool = Executors.newFixedThreadPool(4);

        try {
            var taches = new ArrayList<Callable<String>>();

            for (int i = 0; i < 40; i++) {
                taches.add(identifiants::prochainIdentifiant);
            }

            var resultats = pool.invokeAll(
                    taches,
                    15,
                    TimeUnit.SECONDS
            );

            var uniques = new HashSet<String>();

            for (var resultat : resultats) {
                String id = resultat.get();

                assertTrue(Long.parseLong(id) > 0);
                assertTrue(uniques.add(id));
            }

            assertEquals(40, uniques.size());
        } finally {
            pool.shutdownNow();
            assertTrue(pool.awaitTermination(15, TimeUnit.SECONDS));
        }
    }
}