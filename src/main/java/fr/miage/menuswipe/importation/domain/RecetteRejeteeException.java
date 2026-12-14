package fr.miage.menuswipe.importation.domain;

/** La page ne contient pas de recette exploitable : elle est comptée comme rejetée, et l'import continue. */
public class RecetteRejeteeException extends RuntimeException {

    public RecetteRejeteeException(String raison) {
        super(raison);
    }
}
