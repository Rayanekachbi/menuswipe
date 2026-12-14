package fr.miage.menuswipe.importation.adapter.out.site;

import static org.assertj.core.api.Assertions.assertThat;

import fr.miage.menuswipe.importation.domain.DonneesRecette;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ExtracteurJsonLdTest {

    private final ExtracteurJsonLd extracteur = new ExtracteurJsonLd();

    private static String page(String... blocsJsonLd) {
        StringBuilder html = new StringBuilder("<html><head><title>Recette</title>");
        for (String bloc : blocsJsonLd) {
            html.append("<script type=\"application/ld+json\">").append(bloc).append("</script>");
        }
        return html.append("</head><body><script>var x = 1;</script></body></html>").toString();
    }

    @Test
    void litUneRecetteALaRacine() {
        String recette = """
                {"@context": "https://schema.org", "@type": "Recipe", "name": "Poulet r&ocirc;ti",
                 "recipeYield": "4 personnes", "recipeIngredient": ["1 poulet", "50 g de beurre"],
                 "totalTime": "PT1H30M", "prepTime": "PT15M", "cookTime": "PT1H15M"}
                """;

        assertThat(extracteur.extraire(page(recette))).contains(new DonneesRecette(Optional.of("Poulet rôti"),
                Optional.of("4 personnes"), List.of("1 poulet", "50 g de beurre"), Optional.of("PT1H30M"),
                Optional.of("PT15M"), Optional.of("PT1H15M"), Optional.empty()));
    }

    @Test
    void litLaPhotoQuelleQueSoitSaForme() {
        String adresse = "https://assets.afcdn.com/recipe/poulet.jpg";
        for (String image : List.of(
                "\"" + adresse + "\"",
                "[\"" + adresse + "\", \"https://assets.afcdn.com/recipe/poulet.webp\"]",
                "{\"@type\": \"ImageObject\", \"url\": \"" + adresse + "\", \"width\": 800}",
                "[{\"@type\": \"ImageObject\", \"contentUrl\": \"" + adresse + "\"}]")) {
            String recette = """
                    {"@type": "Recipe", "name": "Poulet", "recipeYield": "4", "recipeIngredient": ["1 poulet"],
                     "image": %s}
                    """.formatted(image);

            assertThat(extracteur.extraire(page(recette))).get().extracting(DonneesRecette::image)
                    .as(image).isEqualTo(Optional.of(adresse));
        }
    }

    @Test
    void uneRecetteSansImageExploitableNAPasDePhoto() {
        for (String image : List.of("\"  \"", "[]", "{\"@type\": \"ImageObject\"}", "42")) {
            String recette = """
                    {"@type": "Recipe", "name": "Poulet", "recipeYield": "4", "recipeIngredient": ["1 poulet"],
                     "image": %s}
                    """.formatted(image);

            assertThat(extracteur.extraire(page(recette))).get().extracting(DonneesRecette::image)
                    .as(image).isEqualTo(Optional.empty());
        }
    }

    @Test
    void trouveLaRecetteDansUnGrapheEtPrefereUnRendementChiffre() {
        String graphe = """
                {"@context": "https://schema.org", "@graph": [
                  {"@type": "WebSite", "name": "Site de cuisine"},
                  {"@type": ["Recipe", "NewsArticle"], "name": "Tarte", "recipeYield": ["six parts", "6"],
                   "recipeIngredient": ["3 pommes"]}]}
                """;

        DonneesRecette donnees = extracteur.extraire(page(graphe)).orElseThrow();

        assertThat(donnees.nom()).contains("Tarte");
        assertThat(donnees.rendement()).contains("6");
        assertThat(donnees.ingredients()).containsExactly("3 pommes");
    }

    @Test
    void trouveLaRecetteDansUnTableauEtDansUnMainEntity() {
        String tableau = """
                [{"@type": "BreadcrumbList"},
                 {"@type": "WebPage", "mainEntity": {"@type": "https://schema.org/Recipe", "name": "Soupe",
                  "recipeYield": 4, "recipeIngredient": "1 l d'eau"}}]
                """;

        DonneesRecette donnees = extracteur.extraire(page(tableau)).orElseThrow();

        assertThat(donnees.rendement()).contains("4");
        assertThat(donnees.ingredients()).containsExactly("1 l d'eau");
        assertThat(donnees.dureeTotale()).isEmpty();
    }

    @Test
    void ignoreUnBlocMalFormeEtLitLeSuivant() {
        String recette = """
                {"@type": "Recipe", "name": "Gratin", "recipeIngredient": ["1 kg de pommes de terre"]}
                """;

        assertThat(extracteur.extraire(page("{ \"@type\": \"Recipe\", ", recette)))
                .map(DonneesRecette::nom).contains(Optional.of("Gratin"));
    }

    @Test
    void sansRecetteLaPageNeDonneRien() {
        assertThat(extracteur.extraire(page("{\"@type\": \"Organization\", \"name\": \"Site\"}"))).isEmpty();
        assertThat(extracteur.extraire("<html><body>Pas de données structurées</body></html>")).isEmpty();
    }

    @Test
    void retireLesBalisesDecodeLesEntitesEtReduitLesBlancs() {
        String recette = """
                {"@type": "Recipe", "name": "Crêpes", "recipeIngredient": [
                  "<b>200&nbsp;g</b> de   farine", "2 c. &agrave; soupe d&#39;huile", "1 pinc&#xE9;e de sel", "  "]}
                """;

        assertThat(extracteur.extraire(page(recette)).orElseThrow().ingredients())
                .containsExactly("200 g de farine", "2 c. à soupe d'huile", "1 pincée de sel");
    }

    @Test
    void tolereLesRetoursALaLigneBrutsEtUneBaliseEnMajuscules() {
        String html = "<SCRIPT TYPE='application/ld+json'>{\"@type\": \"Recipe\", \"name\": \"Gratin\n"
                + "dauphinois\", \"recipeIngredient\": [\"1 kg de pommes de terre\",]}</SCRIPT>";

        assertThat(extracteur.extraire(html).orElseThrow().nom()).contains("Gratin dauphinois");
    }
}
