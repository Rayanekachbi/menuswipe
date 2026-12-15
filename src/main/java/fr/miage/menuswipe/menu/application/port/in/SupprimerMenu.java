package fr.miage.menuswipe.menu.application.port.in;

/** Supprime le menu validé (remise à zéro, F4). */
public interface SupprimerMenu {

    /**
     * Supprime le menu de l'utilisateur ; sans effet s'il n'en a pas.
     *
     * @throws fr.miage.menuswipe.menu.domain.UtilisateurInconnuException si l'utilisateur n'existe pas
     */
    void supprimer(long utilisateurId);

    /** Pour tous les utilisateurs : avant de retirer les recettes que leurs repas désignent. */
    void supprimerTous();
}
