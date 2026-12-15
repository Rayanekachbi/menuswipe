package fr.miage.menuswipe.importation.domain.etiquetage;

import static org.assertj.core.api.Assertions.assertThat;

import fr.miage.menuswipe.importation.domain.analyse.Normaliseur;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VocabulaireCuisineTest {

    @ParameterizedTest(name = "« {0} » : viande {1}, poisson ou volaille {2}, luxe {3}, gras {4}, assaisonnement {5}")
    @CsvSource(delimiter = '|', quoteCharacter = '"', textBlock = """
            Lardons fumés          | true  | false | false | true  | false
            Bœuf haché             | true  | false | false | false | false
            Selle d'agneau         | true  | false | false | false | false
            Bouillon de bœuf       | false | false | false | false | true
            Fond de veau           | false | false | false | false | true
            Steak végétal          | false | false | false | false | false
            Lardons végétaux       | false | false | false | true  | false
            Graisse de canard      | false | false | false | true  | true
            Sauce de poisson       | false | false | false | false | false
            Thon au naturel        | false | true  | false | false | false
            Noix de Saint-Jacques  | false | true  | true  | false | false
            Magret de canard       | false | true  | true  | false | false
            Foie gras de canard    | false | true  | true  | false | false
            Morilles séchées       | false | false | true  | false | false
            Crème fraîche épaisse  | false | false | false | true  | false
            Comté râpé             | false | false | false | true  | false
            Ricotta                | false | false | false | true  | false
            Fromage blanc          | false | false | false | false | false
            Pâte feuilletée        | false | false | false | true  | false
            Beurre doux            | false | false | false | true  | true
            Sel et poivre          | false | false | false | false | true
            Herbes de Provence     | false | false | false | false | true
            Pommes de terre        | false | false | false | false | false
            """)
    void chaqueIngredientEstRangeDansSesFamilles(String nom, boolean viande, boolean poissonOuVolaille,
                                                 boolean luxe, boolean gras, boolean assaisonnement) {
        String simplifie = Normaliseur.simplifier(nom);

        assertThat(VocabulaireCuisine.VIANDE.reconnait(simplifie)).as("viande").isEqualTo(viande);
        assertThat(VocabulaireCuisine.POISSON_OU_VOLAILLE.reconnait(simplifie)).as("poisson ou volaille")
                .isEqualTo(poissonOuVolaille);
        assertThat(VocabulaireCuisine.LUXE.reconnait(simplifie)).as("luxe").isEqualTo(luxe);
        assertThat(VocabulaireCuisine.GRAS.reconnait(simplifie)).as("gras").isEqualTo(gras);
        assertThat(VocabulaireCuisine.ASSAISONNEMENT.reconnait(simplifie)).as("assaisonnement")
                .isEqualTo(assaisonnement);
    }

    @ParameterizedTest(name = "« {0} » est un plat gourmand : {1}")
    @CsvSource(delimiter = '|', quoteCharacter = '"', textBlock = """
            Burger maison au cheddar        | true
            Pizza margherita                | true
            Croque-monsieur                 | true
            Fish and chips                  | true
            Gratin dauphinois               | true
            Tartiflette au reblochon        | true
            Fondue savoyarde                | true
            Fondue de poireaux              | false
            Steak frites                    | true
            Salade de lentilles             | false
            Poulet rôti aux légumes         | false
            Crêpes salées                   | false
            """)
    void lesPlatsGourmandsSeReconnaissentAuNom(String nom, boolean gourmand) {
        assertThat(VocabulaireCuisine.PLAT_GOURMAND.reconnait(Normaliseur.simplifier(nom))).isEqualTo(gourmand);
    }

    @Test
    void unMotCleSeReconnaitAuPlurielMaisJamaisAuMilieuDUnMot() {
        FamilleIngredients famille = FamilleIngredients.de(FamilleIngredients.SANS_EXCLUSION, "lard", "veau");

        assertThat(famille.reconnait("lard fume")).isTrue();
        assertThat(famille.reconnait("tranches de lards")).isTrue();
        assertThat(famille.reconnait("blanquette de veaux")).isTrue();
        assertThat(famille.reconnait("lardons")).isFalse();
        assertThat(famille.reconnait("nouveau")).isFalse();
    }

    @Test
    void unMotDExclusionLEmporteSurUnMotCle() {
        FamilleIngredients famille = FamilleIngredients.de("bouillons?", "boeuf");

        assertThat(famille.reconnait("boeuf bourguignon")).isTrue();
        assertThat(famille.reconnait("bouillon de boeuf")).isFalse();
    }
}
