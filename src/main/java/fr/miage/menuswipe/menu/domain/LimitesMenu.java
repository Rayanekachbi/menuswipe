package fr.miage.menuswipe.menu.domain;

/** Bornes fixées par la fiche F2, partagées par la génération et l'enregistrement d'un menu. */
public final class LimitesMenu {

    public static final int NOMBRE_REPAS_MIN = 1;
    public static final int NOMBRE_REPAS_MAX = 14;
    public static final int NOMBRE_PERSONNES_MIN = 1;
    public static final int NOMBRE_REPAS_AVENTURE_MAX = 2;

    /**
     * En dessous, le menu reposerait trop peu sur les goûts. Un menu de 14 repas se remplit avec
     * 11 plats distincts : avec 15 candidates, une génération réussit donc toujours.
     */
    public static final int SEUIL_RECETTES_AIMEES = 15;

    /** Au-delà, on tire un échantillon : le menu varie et le temps de calcul reste borné. */
    public static final int TAILLE_MAX_ECHANTILLON = 20;

    private LimitesMenu() {
    }

    public static void verifierNombreRepas(int nombreRepas) {
        if (nombreRepas < NOMBRE_REPAS_MIN || nombreRepas > NOMBRE_REPAS_MAX) {
            throw new RegleMenuEnfreinteException("Le nombre de repas doit être compris entre "
                    + NOMBRE_REPAS_MIN + " et " + NOMBRE_REPAS_MAX + " (reçu : " + nombreRepas + ").");
        }
    }

    public static void verifierNombrePersonnes(int nombrePersonnes) {
        if (nombrePersonnes < NOMBRE_PERSONNES_MIN) {
            throw new RegleMenuEnfreinteException("Le nombre de personnes doit être au moins "
                    + NOMBRE_PERSONNES_MIN + " (reçu : " + nombrePersonnes + ").");
        }
    }
}
