package fr.miage.menuswipe.importation.adapter.out.site;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class ReglesRobotsTest {

    private static final String PRODUIT = "MenuSwipe";

    @Test
    void sansRobotsTxtToutEstAutorise() {
        assertThat(ReglesRobots.toutAutorise().autorise("/n-importe/quoi")).isTrue();
    }

    /** Extrait du robots.txt de Marmiton : seul le groupe « * » nous concerne. */
    @Test
    void suitLeGroupeEtoileQuandAucunGroupeNeNousNomme() {
        ReglesRobots regles = ReglesRobots.analyser("""
                User-agent: YahooSeeker*
                User-agent: MSNBOT_Mobile
                Disallow: /

                User-agent: *
                Disallow: /recettes/recette-impression_*
                Disallow: /recipe*
                """, PRODUIT);

        assertThat(regles.autorise("/recettes/index/categorie/plat-principal/2")).isTrue();
        assertThat(regles.autorise("/recettes/recette_poulet-roti_43958.aspx")).isTrue();
        assertThat(regles.autorise("/recettes/recette-impression_43958.aspx")).isFalse();
        assertThat(regles.autorise("/recipe/43958")).isFalse();
    }

    @Test
    void leGroupeQuiNousNommeRemplaceLeGroupeEtoile() {
        ReglesRobots regles = ReglesRobots.analyser("""
                User-agent: *
                Disallow: /

                User-agent: menuswipe
                Disallow: /prive/
                """, PRODUIT);

        assertThat(regles.autorise("/recettes/x")).isTrue();
        assertThat(regles.autorise("/prive/x")).isFalse();
    }

    @Test
    void desLignesUserAgentConsecutivesPartagentLeursRegles() {
        ReglesRobots regles = ReglesRobots.analyser("""
                User-agent: autre-robot
                User-Agent: MenuSwipe
                Disallow: /a/
                """, PRODUIT);

        assertThat(regles.autorise("/a/x")).isFalse();
        assertThat(regles.autorise("/b/x")).isTrue();
    }

    /** Cuisine AZ laisse une ligne vide après « User-agent: * » et écrit « Allow : » avec une espace. */
    @Test
    void uneLigneVideNeTerminePasLeGroupe() {
        ReglesRobots regles = ReglesRobots.analyser("""
                User-agent: *

                Disallow: /payment/
                Allow : /payment/public/
                """, PRODUIT);

        assertThat(regles.autorise("/payment/carte")).isFalse();
        assertThat(regles.autorise("/payment/public/tarifs")).isTrue();
    }

    @Test
    void laRegleLaPlusLongueGagneEtAllowGagneALongueurEgale() {
        ReglesRobots regles = ReglesRobots.analyser("""
                User-agent: *
                Disallow: /a
                Allow: /a/b
                Disallow: /c
                Allow: /c
                """, PRODUIT);

        assertThat(regles.autorise("/a/x")).isFalse();
        assertThat(regles.autorise("/a/b/x")).isTrue();
        assertThat(regles.autorise("/c/x")).isTrue();
    }

    @Test
    void etoileEtDollarSuiventLaRfc() {
        ReglesRobots regles = ReglesRobots.analyser("""
                User-agent: *
                Disallow: /*.htm$
                Disallow: /*?type=*
                """, PRODUIT);

        assertThat(regles.autorise("/page.htm")).isFalse();
        assertThat(regles.autorise("/page.html")).isTrue();
        assertThat(regles.autorise("/liste?type=plat")).isFalse();
        assertThat(regles.autorise("/liste?page=2")).isTrue();
    }

    @Test
    void unDisallowVideNInterditRien() {
        assertThat(ReglesRobots.analyser("User-agent: *\nDisallow:\n", PRODUIT).autorise("/x")).isTrue();
    }

    @Test
    void robotsTxtResteToujoursLisible() {
        ReglesRobots regles = ReglesRobots.analyser("User-agent: *\nDisallow: /\n", PRODUIT);

        assertThat(regles.autorise("/robots.txt")).isTrue();
        assertThat(regles.autorise("/")).isFalse();
    }

    @Test
    void lesCommentairesSontIgnores() {
        ReglesRobots regles = ReglesRobots.analyser("""
                # robots du site
                User-agent: * # tout le monde
                Disallow: /a # privé
                """, PRODUIT);

        assertThat(regles.autorise("/a")).isFalse();
        assertThat(regles.autorise("/b")).isTrue();
    }

    @Test
    void retientLeCrawlDelayDuSeulGroupeApplicable() {
        ReglesRobots regles = ReglesRobots.analyser("""
                User-agent: Pinterest
                Crawl-delay: 10
                Disallow: /

                User-agent: *
                Crawl-delay: 1.5
                Disallow: /x
                """, PRODUIT);

        assertThat(regles.delai()).contains(Duration.ofMillis(1500));
        assertThat(regles.autorise("/a")).isTrue();
    }
}
