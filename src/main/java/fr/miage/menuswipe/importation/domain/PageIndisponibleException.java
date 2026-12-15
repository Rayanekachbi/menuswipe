package fr.miage.menuswipe.importation.domain;

/** Une page n'a pas pu être lue : réseau, code HTTP d'erreur, ou lecture interdite par le robots.txt. */
public class PageIndisponibleException extends RuntimeException {

    public PageIndisponibleException(String message) {
        super(message);
    }

    public PageIndisponibleException(String message, Throwable cause) {
        super(message, cause);
    }
}
