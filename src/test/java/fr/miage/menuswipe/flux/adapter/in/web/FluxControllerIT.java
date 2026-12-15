package fr.miage.menuswipe.flux.adapter.in.web;

import fr.miage.menuswipe.flux.application.port.out.DepotEtatsApprentissage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:flux_api;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH"
})
@AutoConfigureMockMvc
class FluxControllerIT {

    private static final String BASE =
            "/api/v1/utilisateurs/5201/propositions";

    @Autowired
    private MockMvc http;

    @Autowired
    private JdbcTemplate sql;

    @Autowired
    private DepotEtatsApprentissage etats;

    @BeforeEach
    void preparer() {
        sql.update("""
                insert into utilisateur (id, nom, nb_personnes)
                values (5201, 'API A', 2)
                """);

        sql.update("""
                insert into utilisateur (id, nom, nb_personnes)
                values (5202, 'API B', 2)
                """);

        sql.update("""
                insert into ingredient (id, nom, unite)
                values (5301, 'Ingredient API', 'G')
                """);

        for (long id : new long[]{5401, 5402}) {
            sql.update("""
                    insert into recette (id, nom, portions, source)
                    values (?, ?, 2, 'TEST')
                    """, id, "Recette API " + id);

            sql.update("""
                    insert into recette_ingredient
                    (recette_id, ingredient_id, quantite)
                    values (?, 5301, 100)
                    """, id);
        }
    }

    @AfterEach
    void nettoyer() {
        sql.update("""
                delete from reaction where proposition_id in (
                    select id from proposition
                    where utilisateur_id in (5201, 5202)
                )
                """);

        sql.update("""
                delete from etat_apprentissage
                where utilisateur_id in (5201, 5202)
                """);

        sql.update("""
                delete from proposition
                where utilisateur_id in (5201, 5202)
                """);

        sql.update("""
                delete from recette_ingredient
                where recette_id in (5401, 5402)
                """);

        sql.update("delete from recette where id in (5401, 5402)");
        sql.update("delete from ingredient where id = 5301");

        sql.update("""
                delete from utilisateur
                where id in (5201, 5202)
                """);
    }

    @Test
    void creeEtRelitUnePropositionSansApprendre() throws Exception {
        String id = creer();

        http.perform(get(BASE + "/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.propositionId").value(id))
                .andExpect(jsonPath("$.utilisateurId").value("5201"))
                .andExpect(jsonPath("$.recette.nom").isNotEmpty())
                .andExpect(jsonPath("$.recette.portions").value(2))
                .andExpect(jsonPath("$.caracteristiques").doesNotExist());

        assertTrue(etats.trouverParUtilisateurId("5201").isEmpty());
    }

    @Test
    void refuseUnUtilisateurInconnu() throws Exception {
        http.perform(post(
                        "/api/v1/utilisateurs/5999/propositions"
                ))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON
                ));
    }

    @Test
    void refuseUnePropositionInconnue() throws Exception {
        http.perform(get(BASE + "/999999"))
                .andExpect(status().isNotFound());

        reagir("999999", "{\"type\":\"AIME\"}")
                .andExpect(status().isNotFound());
    }

    @Test
    void refuseLaPropositionDUnAutreUtilisateur() throws Exception {
        String id = creer();

        String autre =
                "/api/v1/utilisateurs/5202/propositions/" + id;

        http.perform(get(autre))
                .andExpect(status().isNotFound());

        http.perform(post(autre + "/reactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"AIME\"}"))
                .andExpect(status().isNotFound());

        assertTrue(etats.trouverParUtilisateurId("5202").isEmpty());
    }

    @Test
    void aimeApprendUneSeuleFoisMemeSiLaRequeteEstRepetee()
            throws Exception {
        String id = creer();

        String premiereReponse = reagir(id, "{\"type\":\"AIME\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("AIME"))
                .andExpect(jsonPath("$.propositionId").value(id))
                .andReturn()
                .getResponse()
                .getContentAsString();

        reagir(id, "{\"type\":\"AIME\"}")
                .andExpect(status().isOk())
                .andExpect(content().string(premiereReponse));

        var etat = etats.trouverParUtilisateurId("5201").orElseThrow();

        assertEquals(2.0, etat.coefficientA(0, 0));
        assertEquals(1.0, etat.coefficientB(0));

        assertEquals(
                1L,
                sql.queryForObject(
                        "select count(*) from reaction where proposition_id = ?",
                        Long.class,
                        Long.parseLong(id)
                )
        );
    }

    @Test
    void passerMetAJourLeModeleAvecUneRecompenseNulle()
            throws Exception {
        String id = creer();

        reagir(id, "{\"type\":\"PASSE\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("PASSE"));

        var etat = etats.trouverParUtilisateurId("5201").orElseThrow();

        assertEquals(2.0, etat.coefficientA(0, 0));
        assertEquals(0.0, etat.coefficientB(0));
    }

    @Test
    void refuseUneReactionContradictoire() throws Exception {
        String id = creer();

        reagir(id, "{\"type\":\"AIME\"}")
                .andExpect(status().isOk());

        reagir(id, "{\"type\":\"PASSE\"}")
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON
                ));

        assertEquals(
                1.0,
                etats.trouverParUtilisateurId("5201")
                        .orElseThrow()
                        .coefficientB(0)
        );
    }

    @Test
    void refuseLesCorpsInvalidesSansApprendre() throws Exception {
        String id = creer();

        for (String corps : new String[]{
                "{}",
                "{\"type\":null}",
                "{\"type\":\"AUTRE\"}",
                "pas du json"
        }) {
            reagir(id, corps)
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(
                            MediaType.APPLICATION_PROBLEM_JSON
                    ));
        }

        assertTrue(etats.trouverParUtilisateurId("5201").isEmpty());
    }

    @Test
    void refuseLesIdentifiantsInvalides() throws Exception {
        http.perform(post("/api/v1/utilisateurs/0/propositions"))
                .andExpect(status().isBadRequest());

        http.perform(post("/api/v1/utilisateurs/abc/propositions"))
                .andExpect(status().isBadRequest());

        http.perform(get(BASE + "/0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void renvoie204LorsqueToutesLesRecettesSontExclues()
            throws Exception {
        String premiere = creer();

        reagir(premiere, "{\"type\":\"PASSE\"}")
                .andExpect(status().isOk());

        String suivante = creer();

        reagir(suivante, "{\"type\":\"PASSE\"}")
                .andExpect(status().isOk());

        http.perform(post(BASE))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void reinitialiserOublieLeProfilDeLUtilisateurEtSeulementLeSien() throws Exception {
        String id = creer();
        reagir(id, "{\"type\":\"AIME\"}").andExpect(status().isOk());
        http.perform(post("/api/v1/utilisateurs/5202/propositions")).andExpect(status().isCreated());

        http.perform(delete(BASE)).andExpect(status().isNoContent());

        assertEquals(0L, compter("select count(*) from proposition where utilisateur_id = 5201"));
        assertEquals(0L, compter("select count(*) from reaction"));
        assertTrue(etats.trouverParUtilisateurId("5201").isEmpty());
        assertEquals(1L, compter("select count(*) from proposition where utilisateur_id = 5202"));
        http.perform(post(BASE)).andExpect(status().isCreated());
    }

    @Test
    void reinitialiserUnUtilisateurInconnuRepond404() throws Exception {
        http.perform(delete("/api/v1/utilisateurs/5999/propositions"))
                .andExpect(status().isNotFound());
    }

    @Test
    void lesRoutesF1ApparaissentDansOpenApi() throws Exception {
        String chemin =
                "$.paths['/api/v1/utilisateurs/{utilisateurId}/propositions";

        http.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath(chemin + "'].post").exists())
                .andExpect(jsonPath(
                        chemin + "/{propositionId}'].get"
                ).exists())
                .andExpect(jsonPath(
                        chemin + "/{propositionId}/reactions'].post"
                ).exists())
                .andExpect(jsonPath(chemin + "'].delete").exists());
    }

    private long compter(String requete) {
        return sql.queryForObject(requete, Long.class);
    }

    private String creer() throws Exception {
        String emplacement = http.perform(post(BASE))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.recette.nom").isNotEmpty())
                .andReturn()
                .getResponse()
                .getHeader("Location");

        assertNotNull(emplacement);

        return emplacement.substring(
                emplacement.lastIndexOf('/') + 1
        );
    }

    private ResultActions reagir(String id, String corps)
            throws Exception {
        return http.perform(post(BASE + "/" + id + "/reactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(corps));
    }
}