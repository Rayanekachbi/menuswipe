package fr.miage.menuswipe.utilisateur.adapter.in.web;

import fr.miage.menuswipe.utilisateur.application.port.in.ConsulterUtilisateurs;
import fr.miage.menuswipe.utilisateur.domain.Utilisateur;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Profil de l'utilisateur : le front y lit le nombre de personnes qui préremplit l'écran « Mon menu ». */
@RestController
@RequestMapping("/api/v1/utilisateurs")
@Tag(name = "Utilisateurs")
class UtilisateurController {

    private final ConsulterUtilisateurs utilisateurs;

    UtilisateurController(ConsulterUtilisateurs utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    @GetMapping("/{utilisateurId}")
    @Operation(summary = "Consulter un utilisateur")
    @ApiResponse(responseCode = "200", description = "Utilisateur trouvé")
    @ApiResponse(responseCode = "404", description = "Utilisateur inconnu")
    UtilisateurDto utilisateur(@PathVariable long utilisateurId) {
        return utilisateurs.trouver(utilisateurId)
                .map(UtilisateurDto::depuis)
                .orElseThrow(() -> introuvable(utilisateurId));
    }

    private static ErrorResponseException introuvable(long utilisateurId) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,
                "Aucun utilisateur n'a l'identifiant " + utilisateurId + ".");
        probleme.setTitle("Utilisateur inconnu");
        return new ErrorResponseException(HttpStatus.NOT_FOUND, probleme, null);
    }

    record UtilisateurDto(long id, String nom, int nombrePersonnes) {

        static UtilisateurDto depuis(Utilisateur utilisateur) {
            return new UtilisateurDto(utilisateur.id(), utilisateur.nom(), utilisateur.nombrePersonnes());
        }
    }
}
