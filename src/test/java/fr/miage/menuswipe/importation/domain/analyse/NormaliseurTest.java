package fr.miage.menuswipe.importation.domain.analyse;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class NormaliseurTest {

    @ParameterizedTest(name = "« {0} » → « {1} »")
    @CsvSource(quoteCharacter = '"', value = {
            "Huile d'olive vierge extra, huile olive",
            "huile d'olive, huile olive",
            "Tomates fraîches, tomate",
            "tomate, tomate",
            "Œufs, oeuf",
            "Bœuf haché, boeuf",
            "Pomme de terre, pomme terre",
            "pommes de terre, pomme terre",
            "Tomates cerises, tomate cerise",
            "Oignon rouge, oignon rouge",
            "riz, riz",
            "jus, jus",
            "Poireaux, poireau",
            "Crème fraîche, creme",
            "Champignon(s) de Paris, champignon pari",
            "Sel fin, sel",
            // qualificatifs ajoutés après le premier import réel
            "Ail écrasées, ail",
            "Crevettes décortiquées, crevette",
            "Vin blanc sec, vin blanc",
            "Thym séché, thym",
            "Tomates séchées, tomate sechee",
            "Reblochon de Savoie AOP, reblochon savoie",
            "Poulet fermier, poulet"
    })
    void normaliseLesNomsDIngredients(String nom, String cle) {
        assertThat(Normaliseur.normaliser(nom)).isEqualTo(cle);
    }

    @Test
    void garderLesQualificatifsPlutotQueDeViderLeNom() {
        assertThat(Normaliseur.normaliser("Mûres")).isEqualTo("mure");
        assertThat(Normaliseur.normaliser("fines")).isEqualTo("fine");
    }

    @Test
    void unNomFaitDeMotsVidesDonneUneCleVide() {
        assertThat(Normaliseur.normaliser("de la")).isEmpty();
        assertThat(Normaliseur.normaliser(" - ")).isEmpty();
    }

    @Test
    void estIdempotentSurDesNomsReels() {
        List<String> noms = List.of("Huile d'olive vierge", "Tomates cerises", "Pâte feuilletée", "Pois chiches",
                "Lait de coco", "Échalotes", "Haricots verts", "Noix de cajou", "Bouquet garni", "Gros sel");
        for (String nom : noms) {
            String cle = Normaliseur.normaliser(nom);
            assertThat(Normaliseur.normaliser(cle)).as(nom).isEqualTo(cle);
        }
    }

    @Test
    void simplifierGardeTousLesMotsSansAccentsNiPonctuation() {
        assertThat(Normaliseur.simplifier("Bœuf haché, sel & poivre (frais)"))
                .isEqualTo("boeuf hache sel poivre frais");
    }
}
