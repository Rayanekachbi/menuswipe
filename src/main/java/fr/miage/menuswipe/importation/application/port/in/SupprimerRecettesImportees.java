package fr.miage.menuswipe.importation.application.port.in;

/** Revenir à un catalogue sans import : retirer tout ce que les imports ont ajouté (F4). */
public interface SupprimerRecettesImportees {

    /**
     * Retire les recettes importées, l'historique des imports et les curseurs des sites. Les profils de goût et
     * les menus de tous les utilisateurs, qui désignent ces recettes, sont effacés d'abord. Les recettes de
     * démonstration et les ingrédients restent.
     *
     * @throws fr.miage.menuswipe.importation.domain.suivi.ImportDejaEnCoursException si un import n'est pas fini
     */
    void supprimer();
}
