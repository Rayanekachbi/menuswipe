package fr.miage.menuswipe.menu.domain;

public class UtilisateurInconnuException extends RuntimeException {

    public UtilisateurInconnuException(long utilisateurId) {
        super("Aucun utilisateur n'a l'identifiant " + utilisateurId + ".");
    }
}
