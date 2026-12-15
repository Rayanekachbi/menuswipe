package fr.miage.menuswipe.catalogue.adapter.in.web;

import fr.miage.menuswipe.catalogue.domain.RecetteIntrouvableException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(assignableTypes = EtiquettesController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ErreursCatalogue {

    @ExceptionHandler(RecetteIntrouvableException.class)
    public ProblemDetail introuvable(RecetteIntrouvableException exception) {
        return probleme(HttpStatus.NOT_FOUND, "Recette introuvable", exception.getMessage());
    }

    @ExceptionHandler({HandlerMethodValidationException.class, MethodArgumentTypeMismatchException.class})
    public ProblemDetail demandeInvalide(Exception exception) {
        return probleme(HttpStatus.BAD_REQUEST, "Demande invalide",
                "L'identifiant de la recette doit être un entier strictement positif.");
    }

    private static ProblemDetail probleme(HttpStatus statut, String titre, String detail) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(statut, detail);
        probleme.setTitle(titre);
        return probleme;
    }
}
