package fr.miage.menuswipe.menu.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.miage.menuswipe.catalogue.domain.Ingredient;
import fr.miage.menuswipe.catalogue.domain.Unite;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class ConversionCoursesTest {

    @ParameterizedTest(name = "{1} {2} de « {0} » → {3} {4}")
    @CsvSource(delimiter = '|', quoteCharacter = '"', textBlock = """
            Cumin              | 4   | CUILLERE_CAFE  | 4   | CUILLERE_CAFE
            Cumin              | 5   | CUILLERE_CAFE  | 25  | G
            Sucre              | 100 | CUILLERE_CAFE  | 500 | G
            Sucre              | 1   | CUILLERE_SOUPE | 1   | CUILLERE_SOUPE
            Sucre              | 2   | CUILLERE_SOUPE | 30  | G
            Huile d'olive      | 7   | CUILLERE_SOUPE | 105 | ML
            Sauce soja         | 100 | CUILLERE_CAFE  | 500 | ML
            Sel                | 49  | PINCEE         | 49  | PINCEE
            Sel                | 50  | PINCEE         | 25  | G
            Sel                | 51  | PINCEE         | 26  | G
            """)
    void lesCuilleresEtLesPinceesPassentEnGrammesOuEnMillilitresDesCinqCuilleresACafe(
            String nom, long quantite, Unite unite, long valeurAttendue, Unite uniteAttendue) {
        Ingredient ingredient = new Ingredient(1, nom, unite, OptionalInt.empty());

        assertThat(ConversionCourses.lisible(ingredient, quantite))
                .isEqualTo(new QuantiteLisible(valeurAttendue, uniteAttendue));
    }

    @ParameterizedTest
    @EnumSource(value = Unite.class, names = {"G", "ML", "PIECE"})
    void lesUnitesDAchatNeSontJamaisConverties(Unite unite) {
        Ingredient ingredient = new Ingredient(1, "Farine", unite, OptionalInt.empty());

        assertThat(ConversionCourses.lisible(ingredient, 5000)).isEqualTo(new QuantiteLisible(5000, unite));
    }

    @Test
    void unIngredientVenduEnPaquetsGardeLUniteDeSesPaquets() {
        Ingredient huile = new Ingredient(1, "Huile", Unite.CUILLERE_SOUPE, OptionalInt.of(50));

        assertThat(ConversionCourses.lisible(huile, 60)).isEqualTo(new QuantiteLisible(60, Unite.CUILLERE_SOUPE));
    }

    @ParameterizedTest(name = "« {0} » liquide : {1}")
    @CsvSource(delimiter = '|', quoteCharacter = '"', textBlock = """
            Huile d'olive              | true
            Vinaigre balsamique        | true
            Lait de coco               | true
            Crème fraîche épaisse      | true
            Jus de citron              | true
            Eau de fleur d'oranger     | true
            Vin blanc sec              | true
            Extrait de vanille         | true
            Sucre en poudre            | false
            Moutarde à l'ancienne      | false
            Miel                       | false
            Laitue                     | false
            Saucisse                   | false
            Gâteau                     | false
            """)
    void lesLiquidesSontReconnusAuNomSansSeFaireAvoirParUnDebutDeMot(String nom, boolean liquide) {
        assertThat(ConversionCourses.estLiquide(nom)).isEqualTo(liquide);
    }

    @Test
    void uneQuantiteLisibleEstStrictementPositive() {
        assertThatThrownBy(() -> new QuantiteLisible(0, Unite.G)).isInstanceOf(IllegalArgumentException.class);
    }
}
