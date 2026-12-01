package fr.miage.menuswipe.flux.domain.model;

import fr.miage.menuswipe.flux.domain.algo.CalculateurLinUcb;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EtatLinUcbRestaurationTest {

    private static final String VERSION = "ingredients-v1";

    private static final VecteurCaracteristiques X =
            new VecteurCaracteristiques(
                    VERSION,
                    new double[]{1, 1, 0.5}
            );

    private double[][] identite() {
        return new double[][]{
                {1, 0, 0},
                {0, 1, 0},
                {0, 0, 1}
        };
    }

    @Test
    void conserveLEtatLesScoresEtLaSuiteDeLApprentissage() {
        var avant = new EtatLinUcb(VERSION, 3, 1)
                .apresReaction(X, TypeReaction.AIME);

        double[][] a = new double[3][3];
        double[] b = new double[3];

        for (int i = 0; i < 3; i++) {
            b[i] = avant.coefficientB(i);

            for (int j = 0; j < 3; j++) {
                a[i][j] = avant.coefficientA(i, j);
            }
        }

        var apres = EtatLinUcb.restaurer(VERSION, a, b);

        verifierIdentiques(avant, apres);

        assertEquals(
                new CalculateurLinUcb(avant, 1).evaluer(X),
                new CalculateurLinUcb(apres, 1).evaluer(X)
        );

        verifierIdentiques(
                avant.apresReaction(X, TypeReaction.PASSE),
                apres.apresReaction(X, TypeReaction.PASSE)
        );
    }

    @Test
    void copieLesTableauxPourProtegerLEtat() {
        double[][] a = identite();
        double[] b = {0, 0, 0};

        var etat = EtatLinUcb.restaurer(VERSION, a, b);

        a[0][0] = 999;
        a[1] = new double[]{9, 9, 9};
        b[0] = 999;

        assertEquals(1.0, etat.coefficientA(0, 0));
        assertEquals(1.0, etat.coefficientA(1, 1));
        assertEquals(0.0, etat.coefficientB(0));
    }

    @Test
    void refuseUneVersionAbsente() {
        assertThrows(
                IllegalArgumentException.class,
                () -> EtatLinUcb.restaurer(null, identite(), new double[3])
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> EtatLinUcb.restaurer(" ", identite(), new double[3])
        );
    }

    @Test
    void refuseDesDimensionsInvalides() {
        assertThrows(
                IllegalArgumentException.class,
                () -> EtatLinUcb.restaurer(VERSION, null, new double[3])
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> EtatLinUcb.restaurer(VERSION, identite(), null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> EtatLinUcb.restaurer(VERSION, identite(), new double[2])
        );

        double[][] a = identite();
        a[1] = new double[2];

        assertThrows(
                IllegalArgumentException.class,
                () -> EtatLinUcb.restaurer(VERSION, a, new double[3])
        );

        a[1] = null;

        assertThrows(
                IllegalArgumentException.class,
                () -> EtatLinUcb.restaurer(VERSION, a, new double[3])
        );
    }

    @Test
    void refuseLesValeursNonFinies() {
        for (double valeur : new double[]{
                Double.NaN,
                Double.POSITIVE_INFINITY,
                Double.NEGATIVE_INFINITY
        }) {
            double[][] a = identite();
            a[0][0] = valeur;

            assertThrows(
                    IllegalArgumentException.class,
                    () -> EtatLinUcb.restaurer(VERSION, a, new double[3])
            );

            assertThrows(
                    IllegalArgumentException.class,
                    () -> EtatLinUcb.restaurer(
                            VERSION,
                            identite(),
                            new double[]{valeur, 0, 0}
                    )
            );
        }
    }

    @Test
    void refuseUneMatriceNonSymetrique() {
        double[][] a = identite();
        a[0][1] = 0.5;

        assertThrows(
                IllegalArgumentException.class,
                () -> EtatLinUcb.restaurer(VERSION, a, new double[3])
        );
    }

    @Test
    void refuseUneMatriceNonDefiniePositiveMemeAvecUneDiagonalePositive() {
        double[][] a = {
                {1, 2, 0},
                {2, 1, 0},
                {0, 0, 1}
        };

        assertThrows(
                IllegalArgumentException.class,
                () -> EtatLinUcb.restaurer(VERSION, a, new double[3])
        );
    }

    @Test
    void refuseUneMatriceSinguliere() {
        double[][] a = {
                {1, 1, 0},
                {1, 1, 0},
                {0, 0, 1}
        };

        assertThrows(
                IllegalArgumentException.class,
                () -> EtatLinUcb.restaurer(VERSION, a, new double[3])
        );
    }

    private void verifierIdentiques(EtatLinUcb attendu, EtatLinUcb obtenu) {
        assertEquals(
                attendu.versionDictionnaire(),
                obtenu.versionDictionnaire()
        );
        assertEquals(attendu.dimension(), obtenu.dimension());

        for (int i = 0; i < attendu.dimension(); i++) {
            assertEquals(
                    attendu.coefficientB(i),
                    obtenu.coefficientB(i)
            );

            for (int j = 0; j < attendu.dimension(); j++) {
                assertEquals(
                        attendu.coefficientA(i, j),
                        obtenu.coefficientA(i, j)
                );
            }
        }
    }
}