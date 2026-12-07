package fr.miage.menuswipe.comparaison.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class CalculateurCarboneTest {

    private final CalculateurCarbone calculateur = new CalculateurCarbone();

    @Test
    void retrouveLeCalculManuelDuCroqueMonsieur() {
        // Quantités du catalogue démo ; correspondances AGRIBALYSE de la fiche F3.
        List<CalculateurCarbone.Ligne> lignes = List.of(
                ligne(120, "1", "1.55"), ligne(80, "1", "7.65"),
                ligne(60, "1", "6.31"), ligne(20, "1", "7.94"));

        assertDecimal("0.6677", calculateur.estimerParPortion(lignes, 2).orElseThrow());
    }

    @Test
    void uneDonneeManquanteInterditUnTotalPartiel() {
        var incomplet = new CalculateurCarbone.Ligne(
                80, Optional.of(BigDecimal.ONE), Optional.empty());
        var complet = ligne(120, "1", "1.55");

        assertTrue(calculateur.estimerParPortion(List.of(complet, incomplet), 2).isEmpty());
        assertTrue(calculateur.estimerParPortion(List.of(incomplet, complet), 2).isEmpty());
    }

    @Test
    void neSupposePasUneMasseQuandLaConversionManque() {
        var ligne = new CalculateurCarbone.Ligne(
                2, Optional.empty(), Optional.of(new BigDecimal("3")));

        assertTrue(calculateur.estimerParPortion(List.of(ligne), 2).isEmpty());
    }

    @Test
    void appliqueLaMasseParUniteSansSupposerUnGramme() {
        // Valeurs fictives pour tester les conversions, pas des données alimentaires.
        assertDecimal("0.103",
                calculateur.estimerParPortion(List.of(ligne(100, "1.03", "2")), 2).orElseThrow());
        assertDecimal("0.36",
                calculateur.estimerParPortion(List.of(ligne(3, "80", "3")), 2).orElseThrow());
    }

    @Test
    void distingueUnFacteurNulConnuDuneDonneeAbsente() {
        assertDecimal("0",
                calculateur.estimerParPortion(List.of(ligne(100, "1", "0")), 1).orElseThrow());
    }

    @Test
    void doublerLesQuantitesEtLesPortionsConserveLeResultat() {
        // Données fictives : vérification d'une propriété indépendante des valeurs ADEME.
        var simple = calculateur.estimerParPortion(
                List.of(ligne(150, "1", "2"), ligne(2, "80", "3")), 3);
        var doublee = calculateur.estimerParPortion(
                List.of(ligne(300, "1", "2"), ligne(4, "80", "3")), 6);

        assertEquals(0, simple.orElseThrow().compareTo(doublee.orElseThrow()));
    }

    @Test
    void changerLOrdreDesIngredientsNeChangePasLeTotal() {
        var lignes = new ArrayList<>(
                List.of(ligne(10, "1", "2.5"), ligne(4, "12", "1.7")));
        var avant = calculateur.estimerParPortion(lignes, 2).orElseThrow();

        Collections.reverse(lignes);

        assertEquals(0, avant.compareTo(calculateur.estimerParPortion(lignes, 2).orElseThrow()));
    }

    @Test
    void accepteUneDivisionNonTermineeSansArrondirAuCentime() {
        BigDecimal attendu = BigDecimal.ONE.divide(
                new BigDecimal("3"), MathContext.DECIMAL128);

        assertEquals(attendu,
                calculateur.estimerParPortion(List.of(ligne(1000, "1", "1")), 3).orElseThrow());
    }

    @Test
    void uneRecetteVideNeVautPasZeroCarbone() {
        assertTrue(calculateur.estimerParPortion(List.of(), 2).isEmpty());
    }

    @Test
    void refuseLesDonneesPhysiquementInvalides() {
        assertThrows(IllegalArgumentException.class,
                () -> calculateur.estimerParPortion(List.of(), 0));
        assertThrows(IllegalArgumentException.class,
                () -> calculateur.estimerParPortion(List.of(), -1));
        assertThrows(IllegalArgumentException.class, () -> ligne(0, "1", "2"));
        assertThrows(IllegalArgumentException.class, () -> ligne(-1, "1", "2"));
        assertThrows(IllegalArgumentException.class, () -> ligne(1, "0", "2"));
        assertThrows(IllegalArgumentException.class, () -> ligne(1, "-1", "2"));
        assertThrows(IllegalArgumentException.class, () -> ligne(1, "1", "-2"));
    }

    private static CalculateurCarbone.Ligne ligne(int quantite, String masse, String facteur) {
        return new CalculateurCarbone.Ligne(quantite,
                Optional.of(new BigDecimal(masse)),
                Optional.of(new BigDecimal(facteur)));
    }

    private static void assertDecimal(String attendu, BigDecimal obtenu) {
        assertEquals(0, new BigDecimal(attendu).compareTo(obtenu));
    }
}