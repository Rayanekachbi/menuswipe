package fr.miage.menuswipe.flux.adapter.in.web;

import fr.miage.menuswipe.flux.domain.exception.ReactionDejaEnregistreeException;
import fr.miage.menuswipe.flux.domain.exception.RessourceIntrouvableException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(assignableTypes = FluxController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ErreursFlux {

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ProblemDetail introuvable(
            RessourceIntrouvableException exception
    ) {
        return probleme(
                HttpStatus.NOT_FOUND,
                "Ressource introuvable",
                exception.getMessage()
        );
    }

    @ExceptionHandler(ReactionDejaEnregistreeException.class)
    public ProblemDetail conflit(
            ReactionDejaEnregistreeException exception
    ) {
        return probleme(
                HttpStatus.CONFLICT,
                "Réaction déjà enregistrée",
                exception.getMessage()
        );
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentNotValidException.class,
            HandlerMethodValidationException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ProblemDetail demandeInvalide(Exception exception) {
        return probleme(
                HttpStatus.BAD_REQUEST,
                "Demande invalide",
                "Vérifie les identifiants et le corps JSON. "
                        + "Les identifiants doivent être des entiers positifs "
                        + "et le type de réaction doit être AIME ou PASSE."
        );
    }

    private static ProblemDetail probleme(
            HttpStatus statut,
            String titre,
            String detail
    ) {
        ProblemDetail probleme =
                ProblemDetail.forStatusAndDetail(statut, detail);

        probleme.setTitle(titre);
        return probleme;
    }
}