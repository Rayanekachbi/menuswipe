package fr.miage.menuswipe.importation.adapter.out.site;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.miage.menuswipe.importation.application.port.out.LecteurPage;
import fr.miage.menuswipe.importation.domain.PageIndisponibleException;
import fr.miage.menuswipe.importation.domain.SiteSource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class ListeurPagineTest {

    private static final String SITE = "https://site.test";

    private final Pages pages = new Pages();

    /** Pages de liste en mémoire ; une adresse inconnue répond comme une page absente. */
    private static final class Pages implements LecteurPage {

        final Map<String, String> html = new HashMap<>();
        final List<String> lues = new ArrayList<>();

        void page(int numero, String... liens) {
            html.put(adresse(numero), Arrays.stream(liens)
                    .map(lien -> "<a class=\"carte\" href=\"" + lien + "\">recette</a>")
                    .collect(Collectors.joining("\n", "<html><body>", "</body></html>")));
        }

        @Override
        public String lire(String url) {
            lues.add(url);
            String page = html.get(url);
            if (page == null) {
                throw new PageIndisponibleException("HTTP 404 pour " + url);
            }
            return page;
        }
    }

    private static final class ListeurDeTest extends ListeurPagine {

        private final int nombrePages;

        ListeurDeTest(LecteurPage lecteur, int nombrePages) {
            super(lecteur);
            this.nombrePages = nombrePages;
        }

        @Override
        public SiteSource site() {
            return SiteSource.MARMITON;
        }

        @Override
        protected Optional<String> page(int numero) {
            return numero <= nombrePages ? Optional.of(adresse(numero)) : Optional.empty();
        }

        @Override
        protected Pattern adresseRecette() {
            return Pattern.compile("https://site\\.test/recette-\\d+");
        }
    }

    private static String adresse(int numero) {
        return SITE + "/liste/" + numero;
    }

    private static String recette(int numero) {
        return SITE + "/recette-" + numero;
    }

    private static List<String> recettes(int... numeros) {
        return IntStream.of(numeros).mapToObj(ListeurPagineTest::recette).toList();
    }

    @Test
    void ecarteLesLiensRepetesDuGabaritEtGardeLOrdreDuSite() {
        pages.page(1, recette(900), recette(1), recette(2), recette(3), recette(901));
        pages.page(2, recette(900), recette(4), recette(5), recette(901));
        pages.page(3, recette(6), recette(900));

        assertThat(new ListeurDeTest(pages, 3).lister(0, 10)).isEqualTo(recettes(1, 2, 3, 4, 5, 6));
    }

    @Test
    void normaliseLesLiensEtNeGardeQueLesRecettesDuSite() {
        pages.page(1, "/recette-1", SITE + "/recette-1?utm_source=accueil", "recette-2",
                "https://autre.test/recette-3", "/recette-4#avis", "/recette-5/commentaires");

        assertThat(new ListeurDeTest(pages, 1).lister(0, 10)).isEqualTo(recettes(1, 4));
    }

    @Test
    void renvoieLesRecettesDuRangDemande() {
        pages.page(1, recette(1), recette(2), recette(3), recette(4));
        pages.page(2, recette(5), recette(6), recette(7), recette(8));
        pages.page(3, recette(9), recette(10), recette(11), recette(12));

        assertThat(new ListeurDeTest(pages, 3).lister(5, 4)).isEqualTo(recettes(6, 7, 8, 9));
    }

    @Test
    void neLitQueLesPagesNecessairesMaisToujoursLaDeuxiemePourLeGabarit() {
        for (int numero = 1; numero <= 5; numero++) {
            pages.page(numero, recette(10 * numero), recette(10 * numero + 1));
        }

        assertThat(new ListeurDeTest(pages, 5).lister(0, 2)).isEqualTo(recettes(10, 11));
        assertThat(pages.lues).containsExactly(adresse(1), adresse(2));
    }

    @Test
    void sArreteSurUnePageQuiNApporteRienDeNouveau() {
        pages.page(1, recette(1), recette(2));
        pages.page(2, recette(3), recette(4));
        pages.page(3, recette(3), recette(4));
        pages.page(4, recette(5));

        assertThat(new ListeurDeTest(pages, 4).lister(0, 50)).isEqualTo(recettes(1, 2, 3, 4));
        assertThat(pages.lues).doesNotContain(adresse(4));
    }

    @Test
    void unePageIllisibleApresLaPremiereTermineLaListe() {
        pages.page(1, recette(1), recette(2));
        pages.page(2, recette(3));

        assertThat(new ListeurDeTest(pages, 10).lister(1, 50)).isEqualTo(recettes(2, 3));
    }

    @Test
    void unePremierePageIllisibleFaitEchouerLeListing() {
        assertThatThrownBy(() -> new ListeurDeTest(pages, 3).lister(0, 50))
                .isInstanceOf(PageIndisponibleException.class);
    }

    @Test
    void auDelaDeLaListeIlNYAPlusRien() {
        pages.page(1, recette(1), recette(2));

        assertThat(new ListeurDeTest(pages, 1).lister(2, 50)).isEmpty();
    }

    @Test
    void refuseUnRangNegatif() {
        assertThatThrownBy(() -> new ListeurDeTest(pages, 1).lister(-1, 50))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void lesListeursDesSitesConstruisentLesAdressesDeLeursPages() {
        assertThat(new ListeurMarmiton(pages).page(2))
                .contains("https://www.marmiton.org/recettes/index/categorie/plat-principal/2");
        assertThat(new ListeurCuisineAz(pages).page(3))
                .contains("https://www.cuisineaz.com/categories/plats-cat48816?page=3");
        ListeurSeptCentCinquanteG septCentCinquante = new ListeurSeptCentCinquanteG(pages);
        assertThat(septCentCinquante.page(1)).contains("https://www.750g.com/recettes-plats/traditionnels/");
        assertThat(septCentCinquante.page(11)).isEmpty();
    }

    @Test
    void lesListeursDesSitesReconnaissentLeursAdressesDeRecettes() {
        assertThat(new ListeurMarmiton(pages).adresseRecette()
                .matcher("https://www.marmiton.org/recettes/recette_poulet-roti_43958.aspx").matches()).isTrue();
        assertThat(new ListeurCuisineAz(pages).adresseRecette()
                .matcher("https://www.cuisineaz.com/recettes/veau-marengo-au-cookeo-104606.aspx").matches()).isTrue();
        assertThat(new ListeurSeptCentCinquanteG(pages).adresseRecette()
                .matcher("https://www.750g.com/cassoulet-r98605.htm").matches()).isTrue();
        assertThat(new ListeurMarmiton(pages).adresseRecette()
                .matcher("https://www.marmiton.org/recettes/index/categorie/plat-principal/2").matches()).isFalse();
    }
}
