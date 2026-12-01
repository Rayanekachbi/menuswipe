package fr.miage.menuswipe.flux.domain.exception;

public final class RessourceIntrouvableException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RessourceIntrouvableException(
            String type,
            String identifiant
    ) {
        super(type + " introuvable : " + identifiant);
    }
}