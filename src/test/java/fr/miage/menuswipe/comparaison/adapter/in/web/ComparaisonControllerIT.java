package fr.miage.menuswipe.comparaison.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:comparaison_api;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH"
})
@AutoConfigureMockMvc
@Transactional
class ComparaisonControllerIT {

    private static final String BASE =
            "/api/v1/utilisateurs/8001/comparaisons/recettes";

    @Autowired private MockMvc http;
    @Autowired private JdbcTemplate sql;

    @BeforeEach
    void preparer() {
        // Donnees fictives reservees aux tests.
        // Les calendriers choisis rendent les tests independants du mois reel.
        for (long id : new long[]{8001, 8002, 8003}) {
            sql.update(
                    "insert into utilisateur(id, nom, nb_personnes) values (?, ?, 2)",
                    id, "Test " + id
            );
        }

        for (int n = 1; n <= 4; n++) {
            sql.update(
                    "insert into ingredient(id, nom, unite) values (?, ?, 'G')",
                    8200 + n, "Test " + n
            );

            sql.update(
                    "insert into recette(id, nom, portions, source) values (?, ?, 2, 'TEST')",
                    8100 + n, "Recette " + n
            );

            sql.update("""
                    insert into recette_ingredient
                    (recette_id, ingredient_id, quantite)
                    values (?, ?, 1000)
                    """, 8100 + n, 8200 + n);

            sql.update("""
                    insert into proposition
                    (id, utilisateur_id, recette_id, presentee_le,
                     vecteur, version_caracteristiques)
                    values (?, ?, ?, CURRENT_TIMESTAMP, ARRAY[1.0], 1)
                    """,
                    8300 + n,
                    n == 4 ? 8002 : 8001,
                    8100 + n
            );

            sql.update("""
                    insert into reaction
                    (proposition_id, type, enregistree_le)
                    values (?, 'AIME', CURRENT_TIMESTAMP)
                    """, 8300 + n);
        }

        sql.update("""
                insert into comparaison_reference
                (ingredient_id, facteur_kg_co2e_par_kg, statut_saison,
                 source_carbone, source_saison)
                values (8201, 4, 'DOCUMENTE', 'TEST', 'TEST'),
                       (8202, 1, 'DOCUMENTE', 'TEST', 'TEST'),
                       (8203, NULL, 'INCONNU', '', ''),
                       (8204, 0, 'NON_APPLICABLE', 'TEST', '')
                """);

        for (int mois = 1; mois <= 12; mois++) {
            sql.update("""
                    insert into comparaison_mois_saison(ingredient_id, mois)
                    values (8202, ?)
                    """, mois);
        }
    }

    @Test
    void listeSeulementLesRecettesAimeesDeCetUtilisateur() throws Exception {
        http.perform(get(BASE))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.mois").isString())
                .andExpect(jsonPath("$.recettes.length()").value(3))
                .andExpect(jsonPath("$.recettes[0].id").value(8101))
                .andExpect(jsonPath("$.recettes[0].carboneKgCo2eParPortion").value(2))
                .andExpect(jsonPath("$.recettes[0].saison.pourcentage").value(0))
                .andExpect(jsonPath("$.recettes[1].id").value(8102))
                .andExpect(jsonPath("$.recettes[1].saison.ingredientsDeSaison").value(1))
                .andExpect(jsonPath("$.recettes[2].id").value(8103))
                .andExpect(jsonPath("$.recettes[2].carboneKgCo2eParPortion").value(nullValue()))
                .andExpect(jsonPath("$.recettes[2].saison.statut").value("INDISPONIBLE"))
                .andExpect(jsonPath("$.recettes[2].saison.pourcentage").value(nullValue()));
    }

    @Test
    void compareSansModifierLeMenuNiLesReactions() throws Exception {
        for (String priorite : new String[]{"CARBONE", "SAISON"}) {
            http.perform(get(BASE + "/8101/alternatives")
                            .param("priorite", priorite))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.priorite").value(priorite))
                    .andExpect(jsonPath("$.critereDisponible").value(true))
                    .andExpect(jsonPath("$.reference.id").value(8101))
                    .andExpect(jsonPath("$.alternatives.length()").value(1))
                    .andExpect(jsonPath("$.alternatives[0].id").value(8102))
                    .andExpect(jsonPath("$.alternatives[0].carboneKgCo2eParPortion").value(0.5))
                    .andExpect(jsonPath("$.alternatives[0].saison.pourcentage").value(100));
        }

        assertThat(sql.queryForObject(
                "select count(*) from menu", Integer.class
        )).isZero();

        assertThat(sql.queryForObject(
                "select count(*) from reaction", Integer.class
        )).isEqualTo(4);

        assertThat(sql.queryForObject(
                "select count(*) from etat_apprentissage", Integer.class
        )).isZero();
    }

    @Test
    void distingueUneReferenceNonCalculable() throws Exception {
        for (String priorite : new String[]{"CARBONE", "SAISON"}) {
            http.perform(get(BASE + "/8103/alternatives")
                            .param("priorite", priorite))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.critereDisponible").value(false))
                    .andExpect(jsonPath("$.alternatives").isEmpty());
        }
    }

    @Test
    void distingueUneComparaisonSansAmelioration() throws Exception {
        for (String priorite : new String[]{"CARBONE", "SAISON"}) {
            http.perform(get(BASE + "/8102/alternatives")
                            .param("priorite", priorite))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.critereDisponible").value(true))
                    .andExpect(jsonPath("$.alternatives").isEmpty());
        }
    }

    @Test
    void distingueZeroCarboneEtSaisonNonApplicable() throws Exception {
        String autre =
                "/api/v1/utilisateurs/8002/comparaisons/recettes/8104/alternatives";

        http.perform(get(autre).param("priorite", "CARBONE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.critereDisponible").value(true))
                .andExpect(jsonPath("$.reference.carboneKgCo2eParPortion").value(0))
                .andExpect(jsonPath("$.reference.saison.statut").value("NON_APPLICABLE"))
                .andExpect(jsonPath("$.reference.saison.ingredientsConcernes").value(nullValue()));

        http.perform(get(autre).param("priorite", "SAISON"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.critereDisponible").value(false));
    }

    @Test
    void accepteUnUtilisateurSansRecetteAimee() throws Exception {
        http.perform(get("/api/v1/utilisateurs/8003/comparaisons/recettes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recettes").isEmpty());
    }

    @Test
    void refuseUnUtilisateurInconnu() throws Exception {
        for (String suffixe : new String[]{
                "", "/8101/alternatives?priorite=CARBONE"
        }) {
            verifierErreur(
                    "/api/v1/utilisateurs/8999/comparaisons/recettes" + suffixe,
                    404
            );
        }
    }

    @Test
    void refuseUneRecetteNonAimeeOuInconnue() throws Exception {
        verifierErreur(BASE + "/8104/alternatives?priorite=CARBONE", 404);
        verifierErreur(BASE + "/8999/alternatives?priorite=CARBONE", 404);
    }

    @Test
    void refuseLesIdentifiantsInvalides() throws Exception {
        for (String id : new String[]{
                "0", "-1", "abc", "9999999999999999999999"
        }) {
            verifierErreur(
                    "/api/v1/utilisateurs/" + id + "/comparaisons/recettes",
                    400
            );
            verifierErreur(
                    BASE + "/" + id + "/alternatives?priorite=CARBONE",
                    400
            );
        }
    }

    @Test
    void exigeUnePrioriteValide() throws Exception {
        for (String suffixe : new String[]{
                "", "?priorite=", "?priorite=AUTRE",
                "?priorite=CARBONE,SAISON"
        }) {
            verifierErreur(BASE + "/8101/alternatives" + suffixe, 400);
        }
    }

    @Test
    void publieLesDeuxRoutesDansOpenApi() throws Exception {
        String chemin =
                "$.paths['/api/v1/utilisateurs/{utilisateurId}/comparaisons/recettes";

        http.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath(chemin + "'].get").exists())
                .andExpect(jsonPath(
                        chemin + "/{recetteId}/alternatives'].get"
                ).exists());
    }

    private void verifierErreur(String url, int statut) throws Exception {
        http.perform(get(url))
                .andExpect(status().is(statut))
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON
                ))
                .andExpect(jsonPath("$.status").value(statut))
                .andExpect(jsonPath("$.detail").isNotEmpty());
    }
}