package fr.miage.menuswipe.menu.domain;

/** Le menu aventure demande plus de recettes jamais swipées qu'il n'en reste. */
public class PasAssezDeRecettesJamaisSwipeesException extends RuntimeException {

    public PasAssezDeRecettesJamaisSwipeesException(int disponibles, int demandees) {
        super("Vous avez déjà tout vu : " + demandees + " repas aventure demandés, "
                + disponibles + " recette(s) jamais swipée(s) disponible(s).");
    }
}
