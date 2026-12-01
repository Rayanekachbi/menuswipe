package fr.miage.menuswipe.menu.domain;

/** Une demande ne respecte pas une règle du menu (nombre de repas, de personnes, répétitions…). */
public class RegleMenuEnfreinteException extends RuntimeException {

    public RegleMenuEnfreinteException(String message) {
        super(message);
    }
}
