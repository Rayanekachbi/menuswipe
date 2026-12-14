package fr.miage.menuswipe.importation.adapter.in.web;

import fr.miage.menuswipe.importation.domain.suivi.ImportDejaEnCoursException;
import fr.miage.menuswipe.importation.domain.suivi.ImportIntrouvableException;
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

@RestControllerAdvice(assignableTypes = ImportsController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ErreursImport {

    @ExceptionHandler(ImportIntrouvableException.class)
    public ProblemDetail introuvable(ImportIntrouvableException exception) {
        return probleme(HttpStatus.NOT_FOUND, "Import introuvable", exception.getMessage());
    }

    @ExceptionHandler(ImportDejaEnCoursException.class)
    public ProblemDetail dejaEnCours(ImportDejaEnCoursException exception) {
        return probleme(HttpStatus.CONFLICT, "Import déjà en cours", exception.getMessage());
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentNotValidException.class,
            HandlerMethodValidationException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ProblemDetail demandeInvalide(Exception exception) {
        return probleme(HttpStatus.BAD_REQUEST, "Demande invalide",
                "Le site doit être MARMITON, SEPT_CENT_CINQUANTE_G ou CUISINE_AZ, "
                        + "et l'identifiant d'un import un entier strictement positif.");
    }

    private static ProblemDetail probleme(HttpStatus statut, String titre, String detail) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(statut, detail);
        probleme.setTitle(titre);
        return probleme;
    }
}
