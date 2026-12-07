package fr.miage.menuswipe.comparaison.adapter.in.web;

import fr.miage.menuswipe.comparaison.application.port.in.ConsulterComparaisons;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(assignableTypes = ComparaisonController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ErreursComparaison {

    @ExceptionHandler(ConsulterComparaisons.RessourceIntrouvable.class)
    public ProblemDetail introuvable(
            ConsulterComparaisons.RessourceIntrouvable exception) {

        return probleme(
                HttpStatus.NOT_FOUND,
                "Ressource introuvable",
                exception.getMessage()
        );
    }

    @ExceptionHandler({
            MissingServletRequestParameterException.class,
            HandlerMethodValidationException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ProblemDetail demandeInvalide(Exception exception) {
        return probleme(
                HttpStatus.BAD_REQUEST,
                "Demande invalide",
                "Les identifiants doivent être des entiers positifs. "
                        + "Pour comparer, indique une priorité : CARBONE ou SAISON."
        );
    }

    private static ProblemDetail probleme(
            HttpStatus statut, String titre, String detail) {

        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(
                statut, detail
        );
        probleme.setTitle(titre);
        return probleme;
    }
}