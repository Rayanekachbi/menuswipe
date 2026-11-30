package fr.miage.menuswipe.menu.adapter.in.web;

import fr.miage.menuswipe.menu.domain.MenuIntrouvableException;
import fr.miage.menuswipe.menu.domain.PasAssezDeRecettesAimeesException;
import fr.miage.menuswipe.menu.domain.PasAssezDeRecettesJamaisSwipeesException;
import fr.miage.menuswipe.menu.domain.RecettesInconnuesException;
import fr.miage.menuswipe.menu.domain.RegleMenuEnfreinteException;
import fr.miage.menuswipe.menu.domain.UtilisateurInconnuException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Traduit les exceptions métier de F2 en erreurs RFC 9457 (application/problem+json). Les erreurs techniques
 * de Spring MVC (corps illisible, validation des DTO) sont déjà traduites par Spring Boot.
 */
@RestControllerAdvice(assignableTypes = MenuController.class)
class ErreursMenu {

    @ExceptionHandler(RegleMenuEnfreinteException.class)
    ProblemDetail regleEnfreinte(RegleMenuEnfreinteException e) {
        return probleme(HttpStatus.BAD_REQUEST, "Menu invalide", e);
    }

    @ExceptionHandler(RecettesInconnuesException.class)
    ProblemDetail recettesInconnues(RecettesInconnuesException e) {
        ProblemDetail probleme = probleme(HttpStatus.BAD_REQUEST, "Recette inconnue", e);
        probleme.setProperty("recettesInconnues", e.identifiants());
        return probleme;
    }

    @ExceptionHandler(UtilisateurInconnuException.class)
    ProblemDetail utilisateurInconnu(UtilisateurInconnuException e) {
        return probleme(HttpStatus.NOT_FOUND, "Utilisateur inconnu", e);
    }

    @ExceptionHandler(MenuIntrouvableException.class)
    ProblemDetail menuIntrouvable(MenuIntrouvableException e) {
        return probleme(HttpStatus.NOT_FOUND, "Aucun menu validé", e);
    }

    /** Le front s'appuie sur nombreAimees et seuil pour inviter l'utilisateur à swiper. */
    @ExceptionHandler(PasAssezDeRecettesAimeesException.class)
    ProblemDetail pasAssezDeRecettesAimees(PasAssezDeRecettesAimeesException e) {
        ProblemDetail probleme = probleme(HttpStatus.CONFLICT, "Pas assez de recettes aimées", e);
        probleme.setProperty("nombreAimees", e.nombreAimees());
        probleme.setProperty("seuil", e.seuil());
        return probleme;
    }

    @ExceptionHandler(PasAssezDeRecettesJamaisSwipeesException.class)
    ProblemDetail pasAssezDeRecettesJamaisSwipees(PasAssezDeRecettesJamaisSwipeesException e) {
        return probleme(HttpStatus.CONFLICT, "Pas assez de recettes jamais swipées", e);
    }

    private static ProblemDetail probleme(HttpStatus statut, String titre, RuntimeException e) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(statut, e.getMessage());
        probleme.setTitle(titre);
        return probleme;
    }
}
