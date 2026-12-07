package fr.miage.menuswipe.comparaison.domain;

import static fr.miage.menuswipe.comparaison.domain.CalculateurSaison.StatutIngredient.DOCUMENTE;
import static fr.miage.menuswipe.comparaison.domain.CalculateurSaison.StatutIngredient.INCONNU;
import static fr.miage.menuswipe.comparaison.domain.CalculateurSaison.StatutIngredient.NON_APPLICABLE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Month;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CalculateurSaisonTest {

    private final CalculateurSaison calculateur = new CalculateurSaison();

    @Test
    void compteDeuxIngredientsDeSaisonSurCinq() {
        // Calendriers volontairement réduits au mois testé : jeu de test synthétique.
        var resultat = calculateur.evaluer(List.of(
                documente(1, Month.JULY),
                documente(2, Month.AUGUST),
                documente(3, Month.JUNE),
                documente(4, Month.DECEMBER),
                documente(5, Month.DECEMBER)), Month.DECEMBER);

        assertEquals(CalculateurSaison.StatutResultat.DISPONIBLE, resultat.statut());
        assertEquals(2, resultat.deSaison());
        assertEquals(5, resultat.concernes());
        assertEquals(0, new BigDecimal("40").compareTo(resultat.pourcentage().orElseThrow()));
    }

    @Test
    void ignoreLesIngredientsExplicitementNonApplicables() {
        var resultat = calculateur.evaluer(List.of(
                documente(1, Month.DECEMBER),
                new CalculateurSaison.Ingredient(2, NON_APPLICABLE, Set.of())),
                Month.DECEMBER);

        assertEquals(
                new CalculateurSaison.Resultat(
                        CalculateurSaison.StatutResultat.DISPONIBLE, 1, 1),
                resultat);
    }

    @Test
    void distingueZeroNonApplicableEtIndisponible() {
        var zero = calculateur.evaluer(
                List.of(documente(1, Month.JULY)), Month.DECEMBER);

        var nonApplicable = calculateur.evaluer(
                List.of(new CalculateurSaison.Ingredient(1, NON_APPLICABLE, Set.of())),
                Month.DECEMBER);

        var inconnu = calculateur.evaluer(
                List.of(new CalculateurSaison.Ingredient(1, INCONNU, Set.of())),
                Month.DECEMBER);

        assertEquals(CalculateurSaison.StatutResultat.DISPONIBLE, zero.statut());
        assertEquals(0, zero.pourcentage().orElseThrow().signum());

        assertEquals(CalculateurSaison.StatutResultat.NON_APPLICABLE, nonApplicable.statut());
        assertTrue(nonApplicable.pourcentage().isEmpty());

        assertEquals(CalculateurSaison.StatutResultat.INDISPONIBLE, inconnu.statut());
        assertTrue(inconnu.pourcentage().isEmpty());
    }

    @Test
    void uneInformationInconnueInterditUnComptePartiel() {
        var resultat = calculateur.evaluer(List.of(
                documente(1, Month.DECEMBER),
                new CalculateurSaison.Ingredient(2, INCONNU, Set.of())),
                Month.DECEMBER);

        assertEquals(
                new CalculateurSaison.Resultat(
                        CalculateurSaison.StatutResultat.INDISPONIBLE, 0, 0),
                resultat);
    }

    @Test
    void compteUnIngredientDistinctUneSeuleFois() {
        var ingredient = documente(1, Month.DECEMBER);
        var resultat = calculateur.evaluer(
                List.of(ingredient, ingredient, documente(2, Month.JULY)),
                Month.DECEMBER);

        assertEquals(
                new CalculateurSaison.Resultat(
                        CalculateurSaison.StatutResultat.DISPONIBLE, 1, 2),
                resultat);
    }

    @Test
    void refuseDeuxCalendriersContradictoiresPourUnMemeIngredient() {
        var ingredients = List.of(
                documente(1, Month.JULY),
                documente(1, Month.DECEMBER));

        assertThrows(IllegalArgumentException.class,
                () -> calculateur.evaluer(ingredients, Month.DECEMBER));
    }

    @Test
    void utiliseLeMoisFourniEtNonLeMoisDuJour() {
        var ingredients = List.of(documente(1, Month.JULY, Month.AUGUST));

        assertEquals(1, calculateur.evaluer(ingredients, Month.JULY).deSaison());
        assertEquals(0, calculateur.evaluer(ingredients, Month.JANUARY).deSaison());
    }

    @Test
    void uneListeVideNeProduitPasUneDivisionParZero() {
        assertEquals(CalculateurSaison.StatutResultat.NON_APPLICABLE,
                calculateur.evaluer(List.of(), Month.DECEMBER).statut());
    }

    @Test
    void protegeLeCalendrierContreUneModificationExterieure() {
        var mois = new HashSet<>(Set.of(Month.DECEMBER));
        var ingredient = new CalculateurSaison.Ingredient(1, DOCUMENTE, mois);

        mois.clear();

        assertEquals(1,
                calculateur.evaluer(List.of(ingredient), Month.DECEMBER).deSaison());
        assertThrows(UnsupportedOperationException.class,
                () -> ingredient.moisDeSaison().clear());
    }

    @Test
    void ajouterUnIngredientDeSaisonNePeutPasDiminuerLaProportion() {
        Random aleatoire = new Random(3107);

        for (int essai = 0; essai < 100; essai++) {
            var ingredients = new ArrayList<CalculateurSaison.Ingredient>();
            int nombre = 1 + aleatoire.nextInt(20);

            for (int id = 1; id <= nombre; id++) {
                ingredients.add(documente(
                        id, aleatoire.nextBoolean() ? Month.DECEMBER : Month.JULY));
            }

            var avant = calculateur.evaluer(ingredients, Month.DECEMBER);

            ingredients.add(documente(nombre + 1, Month.DECEMBER));
            var apres = calculateur.evaluer(ingredients, Month.DECEMBER);

            assertTrue(
                    (long) apres.deSaison() * avant.concernes()
                    >= (long) avant.deSaison() * apres.concernes());
            assertTrue(apres.deSaison() <= apres.concernes());
        }
    }

    @Test
    void refuseUnResultatQuiPresenteraitDesComptesIncoherents() {
        assertThrows(IllegalArgumentException.class,
                () -> new CalculateurSaison.Resultat(
                        CalculateurSaison.StatutResultat.DISPONIBLE, 0, 0));

        assertThrows(IllegalArgumentException.class,
                () -> new CalculateurSaison.Resultat(
                        CalculateurSaison.StatutResultat.DISPONIBLE, 3, 2));

        assertThrows(IllegalArgumentException.class,
                () -> new CalculateurSaison.Resultat(
                        CalculateurSaison.StatutResultat.INDISPONIBLE, 1, 2));
    }

    private static CalculateurSaison.Ingredient documente(long id, Month... mois) {
        return new CalculateurSaison.Ingredient(id, DOCUMENTE, Set.of(mois));
    }
}