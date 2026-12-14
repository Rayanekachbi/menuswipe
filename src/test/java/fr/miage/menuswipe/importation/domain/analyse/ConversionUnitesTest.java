package fr.miage.menuswipe.importation.domain.analyse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import fr.miage.menuswipe.catalogue.domain.Unite;
import fr.miage.menuswipe.importation.domain.analyse.ConversionUnites.Conversion;
import org.junit.jupiter.api.Test;

class ConversionUnitesTest {

    @Test
    void convertitAvecLesEquivalencesExactes() {
        assertThat(ConversionUnites.convertir(2, Unite.CUILLERE_SOUPE, Unite.ML)).isEqualTo(exacte(30));
        assertThat(ConversionUnites.convertir(1, Unite.CUILLERE_SOUPE, Unite.CUILLERE_CAFE)).isEqualTo(exacte(3));
        assertThat(ConversionUnites.convertir(1, Unite.CUILLERE_CAFE, Unite.G)).isEqualTo(exacte(5));
        assertThat(ConversionUnites.convertir(4, Unite.PINCEE, Unite.G)).isEqualTo(exacte(2));
        assertThat(ConversionUnites.convertir(7, Unite.PIECE, Unite.PIECE)).isEqualTo(exacte(7));
    }

    @Test
    void convertitMasseEtVolumeAvecUnMillilitrePourUnGramme() {
        assertThat(ConversionUnites.convertir(600, Unite.ML, Unite.G)).isEqualTo(approchee(600));
        assertThat(ConversionUnites.convertir(75, Unite.G, Unite.ML)).isEqualTo(approchee(75));
        assertThat(ConversionUnites.convertir(50, Unite.ML, Unite.PINCEE)).isEqualTo(approchee(100));
    }

    @Test
    void convertitLaPieceAvecCentGrammesPourUnePiece() {
        // les cas du premier import réel Marmiton, qui donnaient 1000 oignons et 20 g de pommes de terre
        assertThat(ConversionUnites.convertir(1000, Unite.G, Unite.PIECE)).isEqualTo(approchee(10));
        assertThat(ConversionUnites.convertir(20, Unite.PIECE, Unite.G)).isEqualTo(approchee(2000));
        assertThat(ConversionUnites.convertir(300, Unite.ML, Unite.PIECE)).isEqualTo(approchee(3));
        assertThat(ConversionUnites.convertir(2, Unite.PIECE, Unite.CUILLERE_SOUPE).quantite())
                .isCloseTo(200.0 / 15, within(1e-9));
    }

    @Test
    void gardeLeNombreEntrePieceEtPincee() {
        // « 2 branches de thym » font 2 pincées ; « ail », sans quantité, vaut 1 pincée, donc 1 pièce
        assertThat(ConversionUnites.convertir(2, Unite.PIECE, Unite.PINCEE)).isEqualTo(approchee(2));
        assertThat(ConversionUnites.convertir(1, Unite.PINCEE, Unite.PIECE)).isEqualTo(approchee(1));
    }

    @Test
    void unAllerRetourRendLaQuantiteDeDepartAvecLaMemeExactitude() {
        for (Unite depuis : Unite.values()) {
            for (Unite vers : Unite.values()) {
                Conversion aller = ConversionUnites.convertir(12, depuis, vers);
                Conversion retour = ConversionUnites.convertir(aller.quantite(), vers, depuis);
                assertThat(retour.quantite()).as("%s → %s → %s", depuis, vers, depuis).isCloseTo(12, within(1e-9));
                assertThat(retour.approchee()).as("%s ↔ %s", depuis, vers).isEqualTo(aller.approchee());
            }
        }
    }

    @Test
    void neDitExactesQueLesEquivalencesDeLaTableFixe() {
        for (Unite depuis : Unite.values()) {
            for (Unite vers : Unite.values()) {
                boolean memeFamille = depuis == vers
                        || (masse(depuis) && masse(vers))
                        || (volume(depuis) && volume(vers));
                assertThat(ConversionUnites.convertir(1, depuis, vers).approchee())
                        .as("%s → %s", depuis, vers)
                        .isEqualTo(!memeFamille);
            }
        }
    }

    @Test
    void arronditAuDessusSansCompterLErreurDArrondi() {
        assertThat(ConversionUnites.arrondirAuDessus(0.2)).isEqualTo(1);
        assertThat(ConversionUnites.arrondirAuDessus(30.2)).isEqualTo(31);
        // 3 × (0,1 + 0,2) × 10 vaut 9,000000000000002 en virgule flottante : c'est 9
        assertThat(ConversionUnites.arrondirAuDessus(3 * (0.1 + 0.2) * 10)).isEqualTo(9);
        assertThat(ConversionUnites.arrondirAuDessus(30)).isEqualTo(30);
    }

    private static boolean masse(Unite unite) {
        return unite == Unite.G || unite == Unite.PINCEE || cuillere(unite);
    }

    private static boolean volume(Unite unite) {
        return unite == Unite.ML || cuillere(unite);
    }

    private static boolean cuillere(Unite unite) {
        return unite == Unite.CUILLERE_SOUPE || unite == Unite.CUILLERE_CAFE;
    }

    private static Conversion exacte(double quantite) {
        return new Conversion(quantite, false);
    }

    private static Conversion approchee(double quantite) {
        return new Conversion(quantite, true);
    }
}
