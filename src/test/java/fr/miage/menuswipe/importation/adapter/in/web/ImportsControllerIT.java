package fr.miage.menuswipe.importation.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import fr.miage.menuswipe.importation.application.port.out.ExecuteurImports;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:imports_api;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH"
})
@AutoConfigureMockMvc
class ImportsControllerIT {

    private static final String IMPORTS = "/api/v1/imports";

    /** Les imports lancés restent en attente : aucun site n'est contacté pendant les tests. */
    @MockitoBean
    private ExecuteurImports executeur;

    @Autowired
    private MockMvc http;

    @Autowired
    private JdbcTemplate sql;

    @AfterEach
    void nettoyer() {
        for (String table : List.of("reaction", "proposition", "etat_apprentissage", "menu", "recette",
                "ingredient", "utilisateur", "import_recettes", "curseur_import")) {
            sql.update("delete from " + table);
        }
    }

    @Test
    void lancerUnImportRepond202AvecSonAdresseDeSuivi() throws Exception {
        lancer("MARMITON")
                .andExpect(status().isAccepted())
                .andExpect(header().string("Location", matchesPattern(".*/api/v1/imports/\\d+")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.site").value("MARMITON"))
                .andExpect(jsonPath("$.statut").value("EN_COURS"))
                .andExpect(jsonPath("$.fin").value(nullValue()))
                .andExpect(jsonPath("$.importees").value(0));

        verify(executeur).executer(any());
    }

    @Test
    void suitUnImportParSonIdentifiant() throws Exception {
        String corps = lancer("CUISINE_AZ").andReturn().getResponse().getContentAsString();
        long id = ((Number) JsonPath.read(corps, "$.id")).longValue();

        http.perform(get(IMPORTS + "/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.site").value("CUISINE_AZ"))
                .andExpect(jsonPath("$.statut").value("EN_COURS"));
    }

    @Test
    void unSecondImportDuMemeSitePendantLePremierRepond409() throws Exception {
        lancer("SEPT_CENT_CINQUANTE_G").andExpect(status().isAccepted());

        lancer("SEPT_CENT_CINQUANTE_G")
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Import déjà en cours"));
        lancer("MARMITON").andExpect(status().isAccepted());
    }

    @Test
    void unSiteInconnuOuAbsentRepond400() throws Exception {
        for (String corps : new String[]{"{\"site\": \"WIKIPEDIA\"}", "{}", "{\"site\": ", ""}) {
            http.perform(post(IMPORTS).contentType(MediaType.APPLICATION_JSON).content(corps))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.title").value("Demande invalide"));
        }
    }

    @Test
    void unImportInconnuRepond404() throws Exception {
        http.perform(get(IMPORTS + "/987654"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Import introuvable"));
    }

    @Test
    void unIdentifiantInvalideRepond400() throws Exception {
        http.perform(get(IMPORTS + "/0")).andExpect(status().isBadRequest());
        http.perform(get(IMPORTS + "/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void supprimerLesRecettesImporteesRepond204EtGardeLaDemonstrationEtLesIngredients() throws Exception {
        sql.update("insert into utilisateur (id, nom, nb_personnes) values (7101, 'Import IT', 2)");
        sql.update("insert into ingredient (id, nom, unite) values (7101, 'Riz IT', 'G')");
        sql.update("insert into recette (id, nom, portions, source, url, active) values "
                + "(7101, 'Risotto IT', 4, 'Marmiton', 'https://www.marmiton.org/recettes/risotto-it.aspx', true), "
                + "(7102, 'Riz cantonais IT', 4, 'DEMO', null, false)");
        sql.update("insert into recette_ingredient (recette_id, ingredient_id, quantite) "
                + "values (7101, 7101, 300), (7102, 7101, 200)");
        // le profil et le menu désignent la recette importée : sans eux d'abord, la base refuserait le retrait
        sql.update("insert into proposition (id, utilisateur_id, recette_id, presentee_le, vecteur, "
                + "version_caracteristiques) values (7101, 7101, 7101, current_timestamp, array[1.0], 1)");
        sql.update("insert into reaction (proposition_id, type, enregistree_le) "
                + "values (7101, 'AIME', current_timestamp)");
        sql.update("insert into menu (id, utilisateur_id, nb_personnes, cree_le) "
                + "values (7101, 7101, 2, current_timestamp)");
        sql.update("insert into repas (menu_id, recette_id) values (7101, 7101)");
        sql.update("insert into curseur_import (site, prochain_rang) values ('MARMITON', 50)");
        sql.update("insert into import_recettes (site, statut, debut, fin, importees, doublons, rejetees, erreurs) "
                + "values ('MARMITON', 'TERMINE', current_timestamp, current_timestamp, 1, 0, 0, 0)");

        http.perform(delete(IMPORTS)).andExpect(status().isNoContent());

        assertThat(compter("recette where url is not null")).isZero();
        assertThat(compter("recette_ingredient where recette_id = 7102")).isEqualTo(1);
        assertThat(compter("ingredient where id = 7101")).isEqualTo(1);
        assertThat(compter("utilisateur where id = 7101")).isEqualTo(1);
        for (String table : List.of("proposition", "reaction", "menu", "repas", "import_recettes",
                "curseur_import")) {
            assertThat(compter(table)).as(table).isZero();
        }
    }

    @Test
    void supprimerPendantUnImportRepond409SansRienEffacer() throws Exception {
        lancer("MARMITON").andExpect(status().isAccepted());

        http.perform(delete(IMPORTS))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Import déjà en cours"));
        assertThat(compter("import_recettes")).isEqualTo(1);
    }

    @Test
    void laSuppressionEstDocumenteeDansOpenApi() throws Exception {
        http.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/imports'].delete.responses['204']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/imports'].delete.responses['409']").exists());
    }

    private long compter(String tableEtCondition) {
        return sql.queryForObject("select count(*) from " + tableEtCondition, Long.class);
    }

    private ResultActions lancer(String site) throws Exception {
        return http.perform(post(IMPORTS)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"site\": \"" + site + "\"}"));
    }
}
