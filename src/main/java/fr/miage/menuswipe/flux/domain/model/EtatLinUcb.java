package fr.miage.menuswipe.flux.domain.model;

import java.util.Objects;

public final class EtatLinUcb {

    private final String versionDictionnaire;
    private final double[][] a;
    private final double[] b;

    public EtatLinUcb(
            String versionDictionnaire,
            int dimension,
            double lambda
    ) {
        if (versionDictionnaire == null
                || versionDictionnaire.isBlank()) {
            throw new IllegalArgumentException(
                    "La version du dictionnaire est obligatoire."
            );
        }

        if (dimension < 3) {
            throw new IllegalArgumentException(
                    "La dimension doit être au moins égale à 3."
            );
        }

        if (!Double.isFinite(lambda) || lambda <= 0) {
            throw new IllegalArgumentException(
                    "Lambda doit être un nombre fini strictement positif."
            );
        }

        this.versionDictionnaire = versionDictionnaire;
        this.a = new double[dimension][dimension];
        this.b = new double[dimension];

        for (int i = 0; i < dimension; i++) {
            this.a[i][i] = lambda;
        }
    }

    private EtatLinUcb(
            String versionDictionnaire,
            double[][] a,
            double[] b
    ) {
        this.versionDictionnaire = versionDictionnaire;
        this.a = a;
        this.b = b;
    }
        /** Reconstruit un état sauvegardé, sans réinitialiser son apprentissage. */
    public static EtatLinUcb restaurer(
            String versionDictionnaire,
            double[][] matriceA,
            double[] vecteurB
    ) {
        if (versionDictionnaire == null || versionDictionnaire.isBlank()) {
            throw new IllegalArgumentException(
                    "La version du dictionnaire est obligatoire."
            );
        }

        if (matriceA == null || vecteurB == null || vecteurB.length < 3
                || matriceA.length != vecteurB.length) {
            throw new IllegalArgumentException(
                    "Les dimensions de A et b sont invalides."
            );
        }

        int taille = vecteurB.length;
        double[][] copieA = new double[taille][];
        double[] copieB = vecteurB.clone();

        for (int i = 0; i < taille; i++) {
            if (matriceA[i] == null || matriceA[i].length != taille) {
                throw new IllegalArgumentException(
                        "La matrice A doit être carrée."
                );
            }

            copieA[i] = matriceA[i].clone();

            if (!Double.isFinite(copieB[i])) {
                throw new IllegalArgumentException(
                        "Le vecteur b doit contenir des nombres finis."
                );
            }

            for (double valeur : copieA[i]) {
                if (!Double.isFinite(valeur)) {
                    throw new IllegalArgumentException(
                            "La matrice A doit contenir des nombres finis."
                    );
                }
            }
        }

        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < i; j++) {
                if (copieA[i][j] != copieA[j][i]) {
                    throw new IllegalArgumentException(
                            "La matrice A doit être symétrique."
                    );
                }
            }
        }

        verifierMatriceDefiniePositive(copieA);

        return new EtatLinUcb(versionDictionnaire, copieA, copieB);
    }

    /** Vérification de validité par Cholesky, comme dans le calculateur existant. */
    private static void verifierMatriceDefiniePositive(double[][] matrice) {
        int taille = matrice.length;
        double[][] l = new double[taille][taille];

        for (int i = 0; i < taille; i++) {
            for (int j = 0; j <= i; j++) {
                double valeur = matrice[i][j];

                for (int k = 0; k < j; k++) {
                    valeur -= l[i][k] * l[j][k];
                }

                if (!Double.isFinite(valeur) || (i == j && valeur <= 0)) {
                    throw new IllegalArgumentException(
                            "La matrice A ne permet pas une factorisation de Cholesky valide."
                    );
                }

                l[i][j] = i == j
                        ? Math.sqrt(valeur)
                        : valeur / l[j][j];

                if (!Double.isFinite(l[i][j])) {
                    throw new IllegalArgumentException(
                            "La matrice A dépasse les limites numériques."
                    );
                }
            }
        }
    }
    /**
     * État adapté à un catalogue qui a gagné des ingrédients (F4).
     *
     * <p>Les nouveaux ingrédients ont les identifiants les plus grands : leurs cases s'insèrent juste avant la
     * dernière composante (lien avec la semaine), qui passe en dernière position. Chacun reçoit λ sur la
     * diagonale de A, 0 ailleurs dans A, et 0 dans b. C'est exactement l'état qu'on aurait obtenu si
     * l'ingrédient avait existé dès le départ sans apparaître dans aucune recette notée : les estimations
     * des recettes existantes ne changent pas.
     *
     * @throws IllegalArgumentException si la dimension diminue : un ingrédient n'est jamais supprimé
     */
    public EtatLinUcb agrandir(int nouvelleDimension, double lambda) {
        int ancienneDimension = dimension();

        if (nouvelleDimension < ancienneDimension) {
            throw new IllegalArgumentException(
                    "Un état ne rétrécit jamais : un ingrédient n'est jamais supprimé du catalogue."
            );
        }

        if (!Double.isFinite(lambda) || lambda <= 0) {
            throw new IllegalArgumentException(
                    "Lambda doit être un nombre fini strictement positif."
            );
        }

        if (nouvelleDimension == ancienneDimension) {
            return this;
        }

        double[][] nouvelA = new double[nouvelleDimension][nouvelleDimension];
        double[] nouveauB = new double[nouvelleDimension];

        for (int i = 0; i < ancienneDimension; i++) {
            int ligne = positionApresAgrandissement(i, ancienneDimension, nouvelleDimension);
            nouveauB[ligne] = b[i];

            for (int j = 0; j < ancienneDimension; j++) {
                int colonne = positionApresAgrandissement(j, ancienneDimension, nouvelleDimension);
                nouvelA[ligne][colonne] = a[i][j];
            }
        }

        for (int nouvelle = ancienneDimension - 1; nouvelle < nouvelleDimension - 1; nouvelle++) {
            nouvelA[nouvelle][nouvelle] = lambda;
        }

        return new EtatLinUcb(versionDictionnaire, nouvelA, nouveauB);
    }

    /** Seule la dernière composante se déplace : les ingrédients existants gardent leur case. */
    private static int positionApresAgrandissement(
            int position,
            int ancienneDimension,
            int nouvelleDimension
    ) {
        return position == ancienneDimension - 1 ? nouvelleDimension - 1 : position;
    }

    public EtatLinUcb apresReaction(
            VecteurCaracteristiques caracteristiques,
            TypeReaction reaction
    ) {
        Objects.requireNonNull(
                caracteristiques,
                "Les caractéristiques sont obligatoires."
        );

        Objects.requireNonNull(
                reaction,
                "Le type de réaction est obligatoire."
        );

        if (caracteristiques.dimension() != dimension()) {
            throw new IllegalArgumentException(
                    "La dimension du vecteur ne correspond pas au modèle."
            );
        }

        if (!versionDictionnaire.equals(
                caracteristiques.versionDictionnaire())) {
            throw new IllegalArgumentException(
                    "La version du dictionnaire ne correspond pas au modèle."
            );
        }

        double recompense = switch (reaction) {
            case AIME -> 1.0;
            case PASSE -> 0.0;
        };

        double[] x = caracteristiques.copieValeurs();
        double[][] nouvelA = new double[dimension()][dimension()];
        double[] nouveauB = new double[dimension()];

        for (int i = 0; i < dimension(); i++) {
            nouveauB[i] = b[i] + recompense * x[i];
            verifierNombreFini(nouveauB[i]);

            for (int j = 0; j < dimension(); j++) {
                nouvelA[i][j] = a[i][j] + x[i] * x[j];
                verifierNombreFini(nouvelA[i][j]);
            }
        }

        return new EtatLinUcb(
                versionDictionnaire,
                nouvelA,
                nouveauB
        );
    }

    public String versionDictionnaire() {
        return versionDictionnaire;
    }

    public int dimension() {
        return b.length;
    }

    public double coefficientA(int ligne, int colonne) {
        return a[ligne][colonne];
    }

    public double coefficientB(int position) {
        return b[position];
    }

    private static void verifierNombreFini(double valeur) {
        if (!Double.isFinite(valeur)) {
            throw new ArithmeticException(
                    "La mise à jour dépasse les limites numériques."
            );
        }
    }
}