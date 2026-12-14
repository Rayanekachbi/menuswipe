package fr.miage.menuswipe.menu.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.miage.menuswipe.menu.application.port.out.PreferencesUtilisateur;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.LongStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/**
 * API de F2 de bout en bout : HTTP simulé → contrôleur → services → JPA → schéma Flyway (H2).
 * Seul le port vers F1 est simulé, pour choisir les recettes aimées et jamais swipées.
 * Chaque test est annulé à la fin (transaction), la base reste vide entre deux tests.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MenuControllerIT {

    private static final long UTILISATEUR = 1001;
    private static final long INCONNU = 9999;
    private static final String MENU = "/api/v1/utilisateurs/" + UTILISATEUR + "/menu";
    private static final String APERCUS = MENU + "/apercus";
    private static final long CARBONARA = 2001;
    private static final long GRATIN = 2002;
    private static final List<Long> AIMEES = LongStream.rangeClosed(2001, 2015).boxed().toList();
    private static final List<Long> JAMAIS_SWIPEES = LongStream.rangeClosed(2016, 2020).boxed().toList();

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @MockitoBean
    private PreferencesUtilisateur preferences;

    @BeforeEach
    void donnees() {
        jdbc.update("insert into utilisateur (id, nom, nb_personnes) values (?, 'Test', 2)", UTILISATEUR);
        jdbc.update("insert into ingredient (id, nom, unite, taille_paquet) values (3001, 'Pâtes', 'G', 500)");
        jdbc.update("insert into ingredient (id, nom, unite, taille_paquet) values (3002, 'Crème', 'ML', 200)");
        jdbc.update("insert into ingredient (id, nom, unite) values (3003, 'Oignon', 'PIECE')");
        jdbc.update("insert into ingredient (id, nom, unite, taille_paquet) values (3004, 'Riz', 'G', 1000)");
        for (long recette = 2001; recette <= 2020; recette++) {
            jdbc.update("insert into recette (id, nom, portions, source) values (?, ?, 4, 'TEST')",
                    recette, "Recette " + recette);
        }
        ligne(CARBONARA, 3001, 400);
        ligne(CARBONARA, 3002, 200);
        ligne(GRATIN, 3001, 400);
        ligne(GRATIN, 3002, 200);
        ligne(GRATIN, 3003, 1);
        for (long recette = 2003; recette <= 2020; recette++) {
            ligne(recette, 3004, (int) (recette - 2000) * 50);
            ligne(recette, 3003, 1);
        }

        when(preferences.recettesAimees(anyLong())).thenReturn(AIMEES);
        when(preferences.recettesJamaisSwipees(anyLong())).thenReturn(JAMAIS_SWIPEES);
        when(preferences.utilites(anyLong(), anyCollection())).thenAnswer(appel -> {
            Collection<Long> recettes = appel.getArgument(1);
            return recettes.stream().collect(Collectors.toMap(Function.identity(), id -> 0.6));
        });
    }

    // --- POST …/menu/apercus -------------------------------------------------------------------------------

    @Test
    void apercuDUnMenuDeSeptRepas() throws Exception {
        apercu("{\"nombreRepas\": 7, \"nombrePersonnes\": 2}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.repas", hasSize(7)))
                .andExpect(jsonPath("$.repas[*].aventure", everyItem(is(false))))
                .andExpect(jsonPath("$.repas[0].nom").isNotEmpty())
                .andExpect(jsonPath("$.nombrePersonnes").value(2))
                .andExpect(jsonPath("$.score").isNumber());
    }

    @Test
    void unApercuNEnregistreRien() throws Exception {
        apercu("{\"nombreRepas\": 3, \"nombrePersonnes\": 2}").andExpect(status().isOk());

        mockMvc.perform(get(MENU)).andExpect(status().isNotFound());
    }

    @Test
    void apercuAvecDeuxRepasAventure() throws Exception {
        apercu("{\"nombreRepas\": 5, \"nombrePersonnes\": 2, \"nombreRepasAventure\": 2}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.repas", hasSize(5)))
                .andExpect(jsonPath("$.repas[0].aventure").value(true))
                .andExpect(jsonPath("$.repas[1].aventure").value(true))
                .andExpect(jsonPath("$.repas[2].aventure").value(false));
    }

    @Test
    void apercuRefusePourUnNombreDeRepasHorsBornes() throws Exception {
        apercu("{\"nombreRepas\": 15, \"nombrePersonnes\": 2}").andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        apercu("{\"nombreRepas\": 0, \"nombrePersonnes\": 2}").andExpect(status().isBadRequest());
    }

    @Test
    void apercuRefuseSansNombreDeRepasOuAvecUnCorpsIllisible() throws Exception {
        apercu("{\"nombrePersonnes\": 2}").andExpect(status().isBadRequest());
        apercu("pas du json").andExpect(status().isBadRequest());
    }

    @Test
    void apercuRefusePourUnNombreDePersonnesHorsBornes() throws Exception {
        apercu("{\"nombreRepas\": 3, \"nombrePersonnes\": 0}").andExpect(status().isBadRequest());
        apercu("{\"nombreRepas\": 3, \"nombrePersonnes\": 51}").andExpect(status().isBadRequest());
    }

    @Test
    void apercuRefusePourTropDeRepasAventure() throws Exception {
        apercu("{\"nombreRepas\": 1, \"nombrePersonnes\": 2, \"nombreRepasAventure\": 2}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Menu invalide"));
    }

    @Test
    void apercuPourUnUtilisateurInconnu() throws Exception {
        mockMvc.perform(post("/api/v1/utilisateurs/" + INCONNU + "/menu/apercus")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nombreRepas\": 3, \"nombrePersonnes\": 2}"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Utilisateur inconnu"));
    }

    @Test
    void sousQuinzeRecettesAimeesConflitQuiInviteASwiper() throws Exception {
        when(preferences.recettesAimees(anyLong())).thenReturn(AIMEES.subList(0, 14));

        apercu("{\"nombreRepas\": 3, \"nombrePersonnes\": 2}")
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.nombreAimees").value(14))
                .andExpect(jsonPath("$.seuil").value(15))
                .andExpect(jsonPath("$.detail").value(containsString("swiper")));
    }

    @Test
    void aventureSansAssezDeRecettesJamaisSwipeesConflit() throws Exception {
        when(preferences.recettesJamaisSwipees(anyLong())).thenReturn(JAMAIS_SWIPEES.subList(0, 1));

        apercu("{\"nombreRepas\": 5, \"nombrePersonnes\": 2, \"nombreRepasAventure\": 2}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Pas assez de recettes jamais swipées"));
    }

    // --- PUT / GET …/menu ----------------------------------------------------------------------------------

    @Test
    void premiereValidationCreeLeMenu() throws Exception {
        valider("{\"recettes\": [2002, 2001, 2002, 2003], \"nombrePersonnes\": 4}")
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith(MENU)))
                .andExpect(jsonPath("$.repas[*].recetteId").value(contains(2002, 2001, 2002, 2003)))
                .andExpect(jsonPath("$.nombrePersonnes").value(4));
    }

    @Test
    void uneNouvelleValidationRemplaceLeMenu() throws Exception {
        valider("{\"recettes\": [2001, 2002], \"nombrePersonnes\": 4}").andExpect(status().isCreated());

        valider("{\"recettes\": [2005], \"nombrePersonnes\": 1}").andExpect(status().isOk());

        mockMvc.perform(get(MENU))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.repas", hasSize(1)))
                .andExpect(jsonPath("$.repas[0].recetteId").value(2005))
                .andExpect(jsonPath("$.nombrePersonnes").value(1));
    }

    @Test
    void validationRefuseeAvecUneRecetteInconnue() throws Exception {
        valider("{\"recettes\": [2001, 7777], \"nombrePersonnes\": 2}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.recettesInconnues[0]").value(7777));
    }

    @Test
    void validationRefuseeSiLaRegleDeRepetitionEstEnfreinte() throws Exception {
        valider("{\"recettes\": [2001, 2001, 2002], \"nombrePersonnes\": 2}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Menu invalide"));
    }

    @Test
    void validationRefuseePourUnMenuVideOuTropLong() throws Exception {
        valider("{\"recettes\": [], \"nombrePersonnes\": 2}").andExpect(status().isBadRequest());
        String quinzeRecettes = LongStream.rangeClosed(2001, 2015).mapToObj(Long::toString)
                .collect(Collectors.joining(", ", "[", "]"));
        valider("{\"recettes\": " + quinzeRecettes + ", \"nombrePersonnes\": 2}").andExpect(status().isBadRequest());
    }

    @Test
    void validationPourUnUtilisateurInconnu() throws Exception {
        mockMvc.perform(put("/api/v1/utilisateurs/" + INCONNU + "/menu")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"recettes\": [2001], \"nombrePersonnes\": 2}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void aucunMenuValide() throws Exception {
        mockMvc.perform(get(MENU))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Aucun menu validé"));
        mockMvc.perform(get(MENU + "/liste-courses")).andExpect(status().isNotFound());
    }

    @Test
    void identifiantDUtilisateurNonNumerique() throws Exception {
        mockMvc.perform(get("/api/v1/utilisateurs/abc/menu")).andExpect(status().isBadRequest());
    }

    // --- GET …/menu/liste-courses --------------------------------------------------------------------------

    @Test
    void listeDeCoursesDuMenuValide() throws Exception {
        valider("{\"recettes\": [2001, 2002], \"nombrePersonnes\": 4}");

        mockMvc.perform(get(MENU + "/liste-courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombrePersonnes").value(4))
                .andExpect(jsonPath("$.lignes[?(@.nom == 'Pâtes')].quantite").value(800))
                .andExpect(jsonPath("$.lignes[?(@.nom == 'Pâtes')].nombrePaquets").value(2))
                .andExpect(jsonPath("$.lignes[?(@.nom == 'Pâtes')].reste").value(200))
                .andExpect(jsonPath("$.lignes[?(@.nom == 'Oignon')].quantite").value(1))
                .andExpect(jsonPath("$.lignes[?(@.nom == 'Oignon')].nombrePaquets").doesNotExist());
    }

    // --- DELETE …/menu ---------------------------------------------------------------------------------------

    @Test
    void supprimerLeMenuValideRepond204EtLeMenuDevientIntrouvable() throws Exception {
        valider("{\"recettes\": [2001, 2002], \"nombrePersonnes\": 4}");

        mockMvc.perform(delete(MENU)).andExpect(status().isNoContent());

        mockMvc.perform(get(MENU)).andExpect(status().isNotFound());
        mockMvc.perform(get(MENU + "/liste-courses")).andExpect(status().isNotFound());
        assertThat(jdbc.queryForObject("select count(*) from repas", Long.class)).isZero();
        mockMvc.perform(delete(MENU)).andExpect(status().isNoContent());
    }

    @Test
    void supprimerLeMenuDUnUtilisateurInconnuRepond404() throws Exception {
        mockMvc.perform(delete("/api/v1/utilisateurs/" + INCONNU + "/menu")).andExpect(status().isNotFound());
    }

    @Test
    void laListeDeCoursesNeCompteQuePeuDeCuilleres() throws Exception {
        jdbc.update("insert into ingredient (id, nom, unite) values (3005, 'Huile de tournesol', 'CUILLERE_SOUPE')");
        jdbc.update("insert into ingredient (id, nom, unite) values (3006, 'Cumin', 'CUILLERE_CAFE')");
        ligne(CARBONARA, 3005, 4);
        ligne(CARBONARA, 3006, 1);
        valider("{\"recettes\": [2001, 2002], \"nombrePersonnes\": 4}");

        mockMvc.perform(get(MENU + "/liste-courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lignes[?(@.nom == 'Huile de tournesol')].unite").value("ML"))
                .andExpect(jsonPath("$.lignes[?(@.nom == 'Huile de tournesol')].quantite").value(60))
                .andExpect(jsonPath("$.lignes[?(@.nom == 'Cumin')].unite").value("CUILLERE_CAFE"))
                .andExpect(jsonPath("$.lignes[?(@.nom == 'Cumin')].quantite").value(1));
    }

    @Test
    void modifierLeProfilNeChangePasLaListeDeCoursesDUnMenuValide() throws Exception {
        valider("{\"recettes\": [2001, 2002], \"nombrePersonnes\": 4}");

        jdbc.update("update utilisateur set nb_personnes = 6 where id = ?", UTILISATEUR);

        mockMvc.perform(get(MENU + "/liste-courses"))
                .andExpect(jsonPath("$.nombrePersonnes").value(4))
                .andExpect(jsonPath("$.lignes[?(@.nom == 'Pâtes')].quantite").value(800));
    }

    // --- Documentation ------------------------------------------------------------------------------------

    @Test
    void lesRoutesDuMenuSontDocumenteesDansOpenApi() throws Exception {
        String base = "$.paths['/api/v1/utilisateurs/{utilisateurId}/menu";
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath(base + "/apercus'].post").exists())
                .andExpect(jsonPath(base + "'].put").exists())
                .andExpect(jsonPath(base + "'].get").exists())
                .andExpect(jsonPath(base + "/liste-courses'].get").exists());
    }

    private ResultActions apercu(String corps) throws Exception {
        return mockMvc.perform(post(APERCUS).contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    private ResultActions valider(String corps) throws Exception {
        return mockMvc.perform(put(MENU).contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    private void ligne(long recette, long ingredient, int quantite) {
        jdbc.update("insert into recette_ingredient (recette_id, ingredient_id, quantite) values (?, ?, ?)",
                recette, ingredient, quantite);
    }
}
