package fr.miage.menuswipe.catalogue.adapter.in.web;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:etiquettes_api;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH"
})
@AutoConfigureMockMvc
class EtiquettesControllerIT {

    @Autowired
    private MockMvc http;

    @Autowired
    private JdbcTemplate sql;

    @BeforeEach
    void preparer() {
        sql.update("""
                insert into recette (id, nom, portions, source, niveau_prix, niveau_healthy,
                                     modele_etiquetage, duree_preparation_minutes, photo_url)
                values (6101, 'Homard IT', 2, 'Marmiton', 3, 2, 'laya-test', 45,
                        'https://assets.afcdn.com/recipe/homard.jpg')
                """);
        sql.update("insert into recette (id, nom, portions, source) values (6102, 'Sans étiquette IT', 2, 'TEST')");
    }

    @AfterEach
    void nettoyer() {
        sql.update("delete from recette where id in (6101, 6102)");
    }

    @Test
    void renvoieLesNiveauxLaDureeEtLaPhotoDUneRecette() throws Exception {
        http.perform(get("/api/v1/recettes/6101/etiquettes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recetteId").value(6101))
                .andExpect(jsonPath("$.niveauPrix").value(3))
                .andExpect(jsonPath("$.niveauHealthy").value(2))
                .andExpect(jsonPath("$.dureePreparationMinutes").value(45))
                .andExpect(jsonPath("$.photo").value("https://assets.afcdn.com/recipe/homard.jpg"));
    }

    @Test
    void uneRecetteSansEtiquetteRenvoieDesNiveauxInconnus() throws Exception {
        http.perform(get("/api/v1/recettes/6102/etiquettes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.niveauPrix").value(nullValue()))
                .andExpect(jsonPath("$.niveauHealthy").value(nullValue()))
                .andExpect(jsonPath("$.dureePreparationMinutes").value(nullValue()))
                .andExpect(jsonPath("$.photo").value(nullValue()));
    }

    @Test
    void uneRecetteInconnueRepond404() throws Exception {
        http.perform(get("/api/v1/recettes/987654/etiquettes"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Recette introuvable"));
    }

    @Test
    void unIdentifiantInvalideRepond400() throws Exception {
        http.perform(get("/api/v1/recettes/0/etiquettes")).andExpect(status().isBadRequest());
        http.perform(get("/api/v1/recettes/abc/etiquettes")).andExpect(status().isBadRequest());
    }
}
