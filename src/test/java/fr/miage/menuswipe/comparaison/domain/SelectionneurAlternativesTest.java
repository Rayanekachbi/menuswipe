package fr.miage.menuswipe.comparaison.domain;

import static fr.miage.menuswipe.comparaison.domain.SelectionneurAlternatives.Priorite.CARBONE;
import static fr.miage.menuswipe.comparaison.domain.SelectionneurAlternatives.Priorite.SAISON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class SelectionneurAlternativesTest {

    private final SelectionneurAlternatives selectionneur = new SelectionneurAlternatives();

    @Test
    void retrouveLesDeuxChoixDeLExempleDeLaFiche() {
        // Valeurs fictives, uniquement destinées à vérifier les règles.
        var recettes = List.of(
                recette(1, "2", 1, 2),
                recette(2, "1", 1, 4),
                recette(3, "3", 1, 1));

        assertEquals(List.of(2L), ids(selectionneur.comparer(1, recettes, CARBONE)));
        assertEquals(List.of(3L), ids(selectionneur.comparer(1, recettes, SAISON)));
    }

    @Test
    void classeLeCarboneCroissantPuisLesIdentifiantsNumeriques() {
        var recettes = List.of(
                recette(1, "3", 1, 2),
                recette(10, "1.0", 1, 4),
                recette(2, "1.00", 1, 2),
                recette(3, "2", 1, 1),
                recette(4, "3", 1, 1));

        assertEquals(List.of(2L, 10L, 3L),
                ids(selectionneur.comparer(1, recettes, CARBONE)));
    }

    @Test
    void classeLaSaisonDecroissanteEtReconnaitLesFractionsEgales() {
        var recettes = List.of(
                recette(1, "1", 1, 4),
                recette(10, "8", 1, 2),
                recette(2, "9", 2, 4),
                recette(3, "7", 3, 4),
                recette(4, "0", 2, 8));

        assertEquals(List.of(3L, 2L, 10L),
                ids(selectionneur.comparer(1, recettes, SAISON)));
    }

    @Test
    void uneRecetteAmeliorantLesDeuxCriteresEstEligibleDansChaqueMode() {
        var recettes = List.of(
                recette(1, "2", 1, 2),
                recette(2, "1", 1, 1));

        assertEquals(List.of(2L), ids(selectionneur.comparer(1, recettes, CARBONE)));
        assertEquals(List.of(2L), ids(selectionneur.comparer(1, recettes, SAISON)));
    }

    @Test
    void accepteUneAlternativeCarboneSansInformationDeSaison() {
        var alternative = new SelectionneurAlternatives.Recette(
                2, "B", Optional.of(BigDecimal.ONE), saisonIndisponible());

        var resultat = selectionneur.comparer(
                1, List.of(recette(1, "2", 1, 2), alternative), CARBONE);

        assertEquals(List.of(2L), ids(resultat));
    }

    @Test
    void accepteUneAlternativeSaisonSansInformationCarbone() {
        var alternative = new SelectionneurAlternatives.Recette(
                2, "B", Optional.empty(), saison(1, 1));

        assertEquals(List.of(2L), ids(selectionneur.comparer(
                1, List.of(recette(1, "2", 1, 2), alternative), SAISON)));
    }

    @Test
    void exclutUneCandidateSansLeCriterePrincipal() {
        var sansCarbone = new SelectionneurAlternatives.Recette(
                2, "B", Optional.empty(), saison(1, 1));

        var sansSaison = new SelectionneurAlternatives.Recette(
                3, "C", Optional.of(BigDecimal.ONE), saisonIndisponible());

        var recettes = List.of(
                recette(1, "2", 1, 2), sansCarbone, sansSaison);

        assertEquals(List.of(3L), ids(selectionneur.comparer(1, recettes, CARBONE)));
        assertEquals(List.of(2L), ids(selectionneur.comparer(1, recettes, SAISON)));
    }

    @Test
    void signaleUnCarboneDeReferenceManquant() {
        var reference = new SelectionneurAlternatives.Recette(
                1, "A", Optional.empty(), saison(1, 2));

        var resultat = selectionneur.comparer(
                1, List.of(reference, recette(2, "1", 1, 1)), CARBONE);

        assertFalse(resultat.critereDisponible());
        assertTrue(resultat.alternatives().isEmpty());
    }

    @Test
    void signaleUneSaisonDeReferenceNonApplicableOuIndisponible() {
        for (var statut : List.of(
                CalculateurSaison.StatutResultat.NON_APPLICABLE,
                CalculateurSaison.StatutResultat.INDISPONIBLE)) {

            var reference = new SelectionneurAlternatives.Recette(
                    1, "A", Optional.of(BigDecimal.ONE),
                    new CalculateurSaison.Resultat(statut, 0, 0));

            var resultat = selectionneur.comparer(
                    1, List.of(reference, recette(2, "2", 1, 1)), SAISON);

            assertFalse(resultat.critereDisponible());
            assertTrue(resultat.alternatives().isEmpty());
        }
    }

    @Test
    void distingueAucuneAmeliorationEtCritereIndisponible() {
        var recettes = List.of(
                recette(1, "1", 1, 1),
                recette(2, "2", 1, 2));

        for (var priorite : SelectionneurAlternatives.Priorite.values()) {
            var resultat = selectionneur.comparer(1, recettes, priorite);

            assertTrue(resultat.critereDisponible());
            assertTrue(resultat.alternatives().isEmpty());
        }
    }

    @Test
    void uneSeuleRecetteNeSeProposePasElleMeme() {
        var resultat = selectionneur.comparer(
                1, List.of(recette(1, "2", 1, 2)), CARBONE);

        assertTrue(resultat.critereDisponible());
        assertTrue(resultat.alternatives().isEmpty());
    }

    @Test
    void refuseUneReferenceQuiNeFaitPasPartieDeLaListe() {
        var recettes = List.of(recette(1, "2", 1, 2));

        assertThrows(IllegalArgumentException.class,
                () -> selectionneur.comparer(99, recettes, CARBONE));

        assertThrows(IllegalArgumentException.class,
                () -> selectionneur.comparer(1, List.of(), CARBONE));
    }

    @Test
    void refuseLesIdentifiantsDupliques() {
        var recettes = List.of(
                recette(1, "2", 1, 2),
                recette(1, "1", 1, 1));

        assertThrows(IllegalArgumentException.class,
                () -> selectionneur.comparer(1, recettes, CARBONE));
    }

    @Test
    void compareAvantLArrondiDAffichage() {
        var recettes = List.of(
                recette(1, "1.004", 1, 2),
                recette(2, "1.003", 1, 2));

        assertEquals(List.of(2L), ids(selectionneur.comparer(1, recettes, CARBONE)));
    }

    @Test
    void neModifiePasLaListeFournieEtProtegeLeResultat() {
        var recettes = new ArrayList<>(List.of(
                recette(1, "3", 1, 2),
                recette(2, "1", 1, 1)));

        var copie = List.copyOf(recettes);
        var resultat = selectionneur.comparer(1, recettes, CARBONE);

        assertEquals(copie, recettes);
        assertThrows(UnsupportedOperationException.class,
                () -> resultat.alternatives().clear());
    }

    private static SelectionneurAlternatives.Recette recette(
            long id, String carbone, int deSaison, int concernes) {

        return new SelectionneurAlternatives.Recette(
                id, "Recette " + id,
                Optional.of(new BigDecimal(carbone)),
                saison(deSaison, concernes));
    }

    private static CalculateurSaison.Resultat saison(int deSaison, int concernes) {
        return new CalculateurSaison.Resultat(
                CalculateurSaison.StatutResultat.DISPONIBLE, deSaison, concernes);
    }

    private static CalculateurSaison.Resultat saisonIndisponible() {
        return new CalculateurSaison.Resultat(
                CalculateurSaison.StatutResultat.INDISPONIBLE, 0, 0);
    }

    private static List<Long> ids(SelectionneurAlternatives.Comparaison resultat) {
        return resultat.alternatives().stream()
                .map(SelectionneurAlternatives.Recette::id)
                .toList();
    }
}