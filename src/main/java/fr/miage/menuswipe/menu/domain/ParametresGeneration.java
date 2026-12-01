package fr.miage.menuswipe.menu.domain;

/**
 * Ce que l'utilisateur demande en cliquant sur « Générer ».
 *
 * @param nombreRepas         k, de 1 à 14
 * @param nombrePersonnes     au moins 1
 * @param nombreRepasAventure r, de 0 à 2 et au plus k : recettes jamais swipées imposées dans le menu
 */
public record ParametresGeneration(int nombreRepas, int nombrePersonnes, int nombreRepasAventure) {

    public ParametresGeneration {
        LimitesMenu.verifierNombreRepas(nombreRepas);
        LimitesMenu.verifierNombrePersonnes(nombrePersonnes);
        if (nombreRepasAventure < 0 || nombreRepasAventure > LimitesMenu.NOMBRE_REPAS_AVENTURE_MAX) {
            throw new RegleMenuEnfreinteException("Le nombre de repas aventure doit être compris entre 0 et "
                    + LimitesMenu.NOMBRE_REPAS_AVENTURE_MAX + " (reçu : " + nombreRepasAventure + ").");
        }
        if (nombreRepasAventure > nombreRepas) {
            throw new RegleMenuEnfreinteException("Le menu ne peut pas contenir plus de repas aventure ("
                    + nombreRepasAventure + ") que de repas (" + nombreRepas + ").");
        }
    }
}
