package fr.miage.menuswipe.importation.domain.suivi;

public class ImportIntrouvableException extends RuntimeException {

    public ImportIntrouvableException(long id) {
        super("Aucun import n'a l'identifiant " + id + ".");
    }
}
