package fr.miage.menuswipe.importation.application.port.out;

/**
 * Effacement des profils de goût et des menus de tous les utilisateurs : leurs propositions, réactions et repas
 * désignent des recettes, qui ne peuvent quitter le catalogue tant qu'ils existent.
 */
public interface EffaceurProfils {

    void effacerTous();
}
