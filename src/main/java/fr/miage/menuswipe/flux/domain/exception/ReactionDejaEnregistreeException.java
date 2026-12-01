package fr.miage.menuswipe.flux.domain.exception;

public final class ReactionDejaEnregistreeException
        extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ReactionDejaEnregistreeException(String propositionId) {
        super(
                "Une autre réaction est déjà enregistrée pour la proposition "
                        + propositionId
        );
    }
}