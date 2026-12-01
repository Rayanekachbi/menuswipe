package fr.miage.menuswipe.menu.domain;

public class MenuIntrouvableException extends RuntimeException {

    public MenuIntrouvableException(long utilisateurId) {
        super("L'utilisateur " + utilisateurId + " n'a pas encore validé de menu.");
    }
}
