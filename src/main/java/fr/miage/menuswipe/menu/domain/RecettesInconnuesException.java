package fr.miage.menuswipe.menu.domain;

import java.util.Collection;
import java.util.List;

/** Un menu à enregistrer contient des recettes absentes du catalogue. */
public class RecettesInconnuesException extends RuntimeException {

    private final List<Long> identifiants;

    public RecettesInconnuesException(Collection<Long> identifiants) {
        super("Recette(s) inconnue(s) : " + identifiants + ".");
        this.identifiants = List.copyOf(identifiants);
    }

    public List<Long> identifiants() {
        return identifiants;
    }
}
