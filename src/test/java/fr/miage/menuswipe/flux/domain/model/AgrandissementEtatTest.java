package fr.miage.menuswipe.flux.domain.model;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.miage.menuswipe.flux.domain.algo.CalculateurLinUcb;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * F4 : quand un import crée des ingrédients, l'état LinUCB et les vecteurs déjà enregistrés sont agrandis.
 * Propriété centrale : agrandir puis apprendre donne exactement l'état qu'on aurait obtenu
 * si les nouveaux ingrédients avaient existé dès le départ.
 */
class AgrandissementEtatTest {

    private static final String VERSION = "ingredients-lien-semaine-v1";
    private static final double LAMBDA = 1.5;
    private static final int REACTIONS = 12;

    @ParameterizedTest(name = "graine {0}")
    @ValueSource(longs = {1, 2, 3, 5, 8, 13, 21, 34, 55, 89})
    void agrandirEquivautAAvoirConnuLesIngredientsDesLeDepart(long graine) {
        Random alea = new Random(graine);
        int petite = 3 + alea.nextInt(6);
        int grande = petite + 1 + alea.nextInt(4);

        EtatLinUcb appris = new EtatLinUcb(VERSION, petite, LAMBDA);
        EtatLinUcb dejaGrand = new EtatLinUcb(VERSION, grande, LAMBDA);

        for (int i = 0; i < REACTIONS; i++) {
            VecteurCaracteristiques vecteur = vecteurAleatoire(alea, petite);
            TypeReaction reaction = alea.nextBoolean() ? TypeReaction.AIME : TypeReaction.PASSE;
            appris = appris.apresReaction(vecteur, reaction);
            dejaGrand = dejaGrand.apresReaction(vecteur.agrandir(grande), reaction);
        }

        assertEtatsEgaux(dejaGrand, appris.agrandir(grande, LAMBDA));
    }

    @ParameterizedTest(name = "graine {0}")
    @ValueSource(longs = {1, 2, 3, 5, 8, 13, 21, 34, 55, 89})
    void lesScoresDesRecettesExistantesNeChangentPas(long graine) {
        Random alea = new Random(graine);
        int petite = 3 + alea.nextInt(6);
        int grande = petite + 1 + alea.nextInt(4);

        EtatLinUcb etat = new EtatLinUcb(VERSION, petite, LAMBDA);
        for (int i = 0; i < REACTIONS; i++) {
            etat = etat.apresReaction(vecteurAleatoire(alea, petite),
                    alea.nextBoolean() ? TypeReaction.AIME : TypeReaction.PASSE);
        }

        CalculateurLinUcb avant = new CalculateurLinUcb(etat, 1.0);
        CalculateurLinUcb apres = new CalculateurLinUcb(etat.agrandir(grande, LAMBDA), 1.0);

        for (int i = 0; i < 5; i++) {
            VecteurCaracteristiques recette = vecteurAleatoire(alea, petite);
            ScoreLinUcb attendu = avant.evaluer(recette);
            ScoreLinUcb obtenu = apres.evaluer(recette.agrandir(grande));
            assertEquals(attendu.estimation(), obtenu.estimation(), 1e-12);
            assertEquals(attendu.bonus(), obtenu.bonus(), 1e-12);
        }
    }

    @Test
    void placeLesNouveauxIngredientsAvantLeLienAvecLaSemaine() {
        EtatLinUcb etat = new EtatLinUcb(VERSION, 3, 1.0)
                .apresReaction(new VecteurCaracteristiques(VERSION, new double[]{1, 1, 0.5}), TypeReaction.AIME);

        EtatLinUcb agrandi = etat.agrandir(5, 2.0);

        // anciennes cases 0, 1, 2 → 0, 1, 4 ; nouvelles cases 2 et 3
        assertAll(
                () -> assertEquals(5, agrandi.dimension()),
                () -> assertEquals(2.0, agrandi.coefficientA(1, 1)),
                () -> assertEquals(0.5, agrandi.coefficientA(1, 4)),
                () -> assertEquals(1.25, agrandi.coefficientA(4, 4)),
                () -> assertEquals(0.5, agrandi.coefficientB(4)),
                () -> assertEquals(2.0, agrandi.coefficientA(2, 2)),
                () -> assertEquals(2.0, agrandi.coefficientA(3, 3)),
                () -> assertEquals(0.0, agrandi.coefficientA(2, 3)),
                () -> assertEquals(0.0, agrandi.coefficientA(0, 2)),
                () -> assertEquals(0.0, agrandi.coefficientB(2)),
                () -> assertEquals(0.0, agrandi.coefficientB(3))
        );
    }

    @Test
    void neChangeRienSansNouvelIngredient() {
        EtatLinUcb etat = new EtatLinUcb(VERSION, 4, 1.0);
        VecteurCaracteristiques vecteur = new VecteurCaracteristiques(VERSION, new double[]{1, 0, 1, 0.25});

        assertSame(etat, etat.agrandir(4, 1.0));
        assertSame(vecteur, vecteur.agrandir(4));
    }

    @Test
    void refuseDeRetrecir() {
        EtatLinUcb etat = new EtatLinUcb(VERSION, 5, 1.0);
        VecteurCaracteristiques vecteur = new VecteurCaracteristiques(VERSION, new double[]{1, 0, 1, 0.25});

        assertThrows(IllegalArgumentException.class, () -> etat.agrandir(4, 1.0));
        assertThrows(IllegalArgumentException.class, () -> vecteur.agrandir(3));
    }

    @Test
    void refuseUnLambdaInvalide() {
        EtatLinUcb etat = new EtatLinUcb(VERSION, 3, 1.0);

        assertThrows(IllegalArgumentException.class, () -> etat.agrandir(4, 0.0));
        assertThrows(IllegalArgumentException.class, () -> etat.agrandir(4, Double.NaN));
    }

    @Test
    void agrandirUnVecteurInsereDesZerosAvantLeLienAvecLaSemaine() {
        VecteurCaracteristiques vecteur = new VecteurCaracteristiques(VERSION, new double[]{1, 1, 0, 0.75});

        assertArrayEquals(new double[]{1, 1, 0, 0, 0, 0.75}, vecteur.agrandir(6).copieValeurs());
    }

    private static VecteurCaracteristiques vecteurAleatoire(Random alea, int dimension) {
        double[] valeurs = new double[dimension];
        valeurs[0] = 1.0;
        for (int i = 1; i < dimension - 1; i++) {
            valeurs[i] = alea.nextBoolean() ? 1.0 : 0.0;
        }
        valeurs[dimension - 1] = alea.nextInt(4) / 3.0;
        return new VecteurCaracteristiques(VERSION, valeurs);
    }

    private static void assertEtatsEgaux(EtatLinUcb attendu, EtatLinUcb obtenu) {
        assertEquals(attendu.dimension(), obtenu.dimension());
        for (int i = 0; i < attendu.dimension(); i++) {
            assertEquals(attendu.coefficientB(i), obtenu.coefficientB(i), 0.0, "b[" + i + "]");
            for (int j = 0; j < attendu.dimension(); j++) {
                assertEquals(attendu.coefficientA(i, j), obtenu.coefficientA(i, j), 0.0,
                        "A[" + i + "][" + j + "]");
            }
        }
    }
}
