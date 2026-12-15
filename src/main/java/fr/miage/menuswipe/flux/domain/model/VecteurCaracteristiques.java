package fr.miage.menuswipe.flux.domain.model;

public final class VecteurCaracteristiques {

    private final String versionDictionnaire;
    private final double[] valeurs;

    public VecteurCaracteristiques(
            String versionDictionnaire,
            double[] valeurs
    ) {
        if (versionDictionnaire == null
                || versionDictionnaire.isBlank()) {
            throw new IllegalArgumentException(
                    "La version des caractéristiques est obligatoire."
            );
        }

        if (valeurs == null || valeurs.length < 3) {
            throw new IllegalArgumentException(
                    "Le vecteur doit contenir une constante, "
                            + "au moins un indicateur d'ingrédient "
                            + "et le lien avec les recettes aimées récemment."
            );
        }

        double[] copie = valeurs.clone();

        for (double valeur : copie) {
            if (!Double.isFinite(valeur)) {
                throw new IllegalArgumentException(
                        "Toutes les caractéristiques doivent être finies."
                );
            }
        }

        if (copie[0] != 1.0) {
            throw new IllegalArgumentException(
                    "La première caractéristique doit être égale à 1."
            );
        }

        for (int i = 1; i < copie.length - 1; i++) {
            if (copie[i] != 0.0 && copie[i] != 1.0) {
                throw new IllegalArgumentException(
                        "Chaque indicateur d'ingrédient doit valoir 0 ou 1."
                );
            }
        }

        double lienSemaine = copie[copie.length - 1];

        if (lienSemaine < 0.0 || lienSemaine > 1.0) {
            throw new IllegalArgumentException(
                    "Le lien avec les recettes aimées récemment "
                            + "doit être compris entre 0 et 1."
            );
        }

        this.versionDictionnaire = versionDictionnaire;
        this.valeurs = copie;
    }

    /**
     * Identifie l'ordre des ingrédients et la définition
     * des caractéristiques utilisées dans le vecteur.
     */
    public String versionDictionnaire() {
        return versionDictionnaire;
    }

    public int dimension() {
        return valeurs.length;
    }

    public double valeur(int position) {
        return valeurs[position];
    }

    public double[] copieValeurs() {
        return valeurs.clone();
    }

    /**
     * Vecteur d'une recette présentée avant que le catalogue ne gagne des ingrédients (F4).
     * Elle ne contient aucun de ces ingrédients : leurs indicateurs valent 0 et s'insèrent juste avant
     * le lien avec la semaine, comme dans {@link EtatLinUcb#agrandir(int, double)}.
     *
     * @throws IllegalArgumentException si la dimension diminue
     */
    public VecteurCaracteristiques agrandir(int nouvelleDimension) {
        if (nouvelleDimension < valeurs.length) {
            throw new IllegalArgumentException(
                    "Un vecteur ne rétrécit jamais : un ingrédient n'est jamais supprimé du catalogue."
            );
        }

        if (nouvelleDimension == valeurs.length) {
            return this;
        }

        double[] agrandies = new double[nouvelleDimension];
        System.arraycopy(valeurs, 0, agrandies, 0, valeurs.length - 1);
        agrandies[nouvelleDimension - 1] = valeurs[valeurs.length - 1];

        return new VecteurCaracteristiques(versionDictionnaire, agrandies);
    }
}