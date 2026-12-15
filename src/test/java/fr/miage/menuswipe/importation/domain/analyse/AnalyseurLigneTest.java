package fr.miage.menuswipe.importation.domain.analyse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import fr.miage.menuswipe.catalogue.domain.Unite;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AnalyseurLigneTest {

    @ParameterizedTest(name = "« {0} »")
    @CsvSource(delimiter = '|', quoteCharacter = '"', value = {
            // critères d'acceptation de la fiche
            "2 c. à soupe d'huile d'olive vierge | 2    | CUILLERE_SOUPE | Huile d'olive        | huile olive",
            "1 pincée de sel                     | 1    | PINCEE         | Sel                  | sel",
            "sel                                 | 1    | PINCEE         | Sel                  | sel",
            "2 à 3 tomates                       | 2    | PIECE          | Tomates              | tomate",
            "3 tomates cerises                   | 3    | PIECE          | Tomates cerises      | tomate cerise",
            "200 g de tomates fraîches           | 200  | G              | Tomates              | tomate",
            // fourchettes, fractions, décimales
            "2-3 oignons                         | 2    | PIECE          | Oignons              | oignon",
            "2 ou 3 carottes                     | 2    | PIECE          | Carottes             | carotte",
            "½ citron                            | 0.5  | PIECE          | Citron               | citron",
            "1/2 citron                          | 0.5  | PIECE          | Citron               | citron",
            "1 1/2 l de lait                     | 1500 | ML             | Lait                 | lait",
            "1,2 kg de pommes de terre           | 1200 | G              | Pommes de terre      | pomme terre",
            // conversions vers g et ml
            "25 cl de bière                      | 250  | ML             | Bière                | biere",
            "200g de farine                      | 200  | G              | Farine               | farine",
            "4 c.à.s de sucre                    | 4    | CUILLERE_SOUPE | Sucre                | sucre",
            "1 cuillère à café de cumin          | 1    | CUILLERE_CAFE  | Cumin                | cumin",
            "une pincée de muscade               | 1    | PINCEE         | Muscade              | muscade",
            // contenants comptés à la pièce
            "2 gousses d'ail                     | 2    | PIECE          | Ail                  | ail",
            "2 Gousse Ail                        | 2    | PIECE          | Ail                  | ail",
            "1 Bouquet(s) garni(s)               | 1    | PIECE          | Bouquet garni        | bouquet garni",
            "1 bouquet de persil                 | 1    | PIECE          | Persil               | persil",
            // compléments coupés, marques de pluriel retirées
            "1 poulet à rôtir d'environ 1,2 kg   | 1    | PIECE          | Poulet               | poulet",
            "Sel ou sel fin                      | 1    | PINCEE         | Sel                  | sel",
            "150 g Champignon(s) de paris        | 150  | G              | Champignon de paris  | champignon pari",
            "1 boîte de tomates pelées (400 g)   | 1    | PIECE          | Tomates pelées       | tomate pelee",
            // lignes du premier import réel (Marmiton) : mesures et contenants courants
            "2 cuillères d'huile d'olive         | 2    | CUILLERE_SOUPE | Huile d'olive        | huile olive",
            "1 filet d'huile d'olive             | 1    | CUILLERE_SOUPE | Huile d'olive        | huile olive",
            "1 filet mignon de porc              | 1    | PIECE          | Filet mignon de porc | filet mignon porc",
            "1 noix de beurre                    | 10   | G              | Beurre               | beurre",
            "50 g de noix                        | 50   | G              | Noix                 | noi",
            "1 verre de vin blanc                | 200  | ML             | Vin blanc            | vin blanc",
            "verre de vin blanc sec              | 200  | ML             | Vin blanc            | vin blanc",
            "1 bouteille de vin rouge            | 750  | ML             | Vin rouge            | vin rouge",
            "litre de lait                       | 1000 | ML             | Lait                 | lait",
            "1 petit pot de crème                | 1    | PIECE          | Crème                | creme",
            "1 bonne poignée de gros sel         | 1    | PIECE          | Sel                  | sel",
            "1 boîte de 400 g de tomates concassées | 400 | G           | Tomates concassées   | tomate concassee",
            "2 boîtes de 400 g de pois chiches   | 800  | G              | Pois chiches         | poi chiche",
            // qualificatifs et compléments
            "3 gousses d'ail écrasées            | 3    | PIECE          | Ail                  | ail",
            "2 gousses d'ail en lamelles         | 2    | PIECE          | Ail                  | ail",
            "ail selon le goût                   | 1    | PINCEE         | Ail                  | ail",
            "200 g de champignons de Paris avec son jus | 200 | G      | Champignons de Paris | champignon pari",
            "1 cube de bouillon de volaille dilué dans un verre d'eau | 1 | PIECE | Bouillon de volaille | bouillon volaille",
            "1 côte de boeuf 6 cm d'épaisseur    | 1    | PIECE          | Côte de boeuf        | cote boeuf",
            "1 oignon piqué de 2 clous de girofle | 1   | PIECE          | Oignon               | oignon",
            "1 reblochon bien fait               | 1    | PIECE          | Reblochon            | reblochon",
            "200 g de crevettes décortiquées     | 200  | G              | Crevettes            | crevette"
    })
    void analyseUneLigne(String ligne, double quantite, Unite unite, String nomAffiche, String cle) {
        LigneAnalysee analysee = AnalyseurLigne.analyser(ligne).orElseThrow();

        assertThat(analysee.quantite()).isCloseTo(quantite, within(1e-9));
        assertThat(analysee.unite()).isEqualTo(unite);
        assertThat(analysee.nomAffiche()).isEqualTo(nomAffiche);
        assertThat(analysee.cle()).isEqualTo(cle);
    }

    @Test
    void uneLigneSansNomNEstPasUnIngredient() {
        assertThat(AnalyseurLigne.analyser("2")).isEmpty();
        assertThat(AnalyseurLigne.analyser("-")).isEmpty();
        assertThat(AnalyseurLigne.analyser("200 g de")).isEmpty();
    }

    @Test
    void neConfondPasUnNomAvecUneUnite() {
        // « Gros sel » ne commence pas par « g », ni « Lait » par « l », ni « Cacao » par « cac »
        assertThat(AnalyseurLigne.analyser("Gros sel").orElseThrow().cle()).isEqualTo("sel");
        assertThat(AnalyseurLigne.analyser("2 litres de lait").orElseThrow().unite()).isEqualTo(Unite.ML);
        assertThat(AnalyseurLigne.analyser("Lait").orElseThrow().cle()).isEqualTo("lait");
        assertThat(AnalyseurLigne.analyser("30 g de cacao").orElseThrow().cle()).isEqualTo("cacao");
    }

    @Test
    void lesValeursEcritesSontLues() {
        assertThat(AnalyseurLigne.valeur("1,5")).isEqualTo(1.5);
        assertThat(AnalyseurLigne.valeur("1 / 2")).isEqualTo(0.5);
        assertThat(AnalyseurLigne.valeur("1½")).isEqualTo(1.5);
        assertThat(AnalyseurLigne.valeur("1 ½")).isEqualTo(1.5);
        assertThat(AnalyseurLigne.valeur("1/0")).isZero();
    }
}
