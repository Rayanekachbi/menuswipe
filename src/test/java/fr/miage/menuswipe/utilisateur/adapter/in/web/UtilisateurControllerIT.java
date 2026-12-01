package fr.miage.menuswipe.utilisateur.adapter.in.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UtilisateurControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void utilisateurAvecSonNombreDePersonnes() throws Exception {
        jdbc.update("insert into utilisateur (id, nom, nb_personnes) values (1001, 'Test', 3)");

        mockMvc.perform(get("/api/v1/utilisateurs/1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Test"))
                .andExpect(jsonPath("$.nombrePersonnes").value(3));
    }

    @Test
    void utilisateurInconnu() throws Exception {
        mockMvc.perform(get("/api/v1/utilisateurs/9999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Utilisateur inconnu"));
    }
}
