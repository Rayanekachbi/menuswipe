package fr.miage.menuswipe.catalogue.domain;

/** Aucune recette ne porte cet identifiant. */
public class RecetteIntrouvableException extends RuntimeException {

    public RecetteIntrouvableException(long recetteId) {
        super("Aucune recette n'a l'identifiant " + recetteId + ".");
    }
}
