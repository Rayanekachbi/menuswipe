package fr.miage.menuswipe.comparaison.adapter.in.web;

import com.fasterxml.jackson.annotation.JsonInclude;
import fr.miage.menuswipe.comparaison.application.port.in.ConsulterComparaisons;
import fr.miage.menuswipe.comparaison.domain.CalculateurSaison;
import fr.miage.menuswipe.comparaison.domain.SelectionneurAlternatives;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/utilisateurs/{utilisateurId}/comparaisons/recettes")
@Tag(
        name = "Comparaisons",
        description = "Alternatives carbone ou saison parmi les recettes aimées (F3)"
)
@ApiResponse(responseCode = "400", description = "Identifiant ou priorité invalide")
@ApiResponse(
        responseCode = "404",
        description = "Utilisateur inconnu ou recette absente des recettes aimées"
)
public class ComparaisonController {

    private final ConsulterComparaisons service;

    public ComparaisonController(ConsulterComparaisons service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lister les recettes aimées et leurs indicateurs du mois")
    @ApiResponse(
            responseCode = "200",
            description = "Liste retournée, éventuellement vide"
    )
    public ResponseEntity<RecettesDto> lister(
            @PathVariable("utilisateurId") @Positive long utilisateurId) {

        var resultat = service.lister(utilisateurId);

        var dto = new RecettesDto(
                resultat.mois().toString(),
                resultat.recettes().stream()
                        .map(RecetteDto::depuis)
                        .toList()
        );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(dto);
    }

    @GetMapping("/{recetteId}/alternatives")
    @Operation(
            summary = "Comparer une recette aimée selon CARBONE ou SAISON",
            description = "Lecture seule, sans modifier le menu. "
                    + "critereDisponible=false signifie que l'indicateur choisi "
                    + "est indisponible ou non applicable pour la référence. "
                    + "Une liste vide avec critereDisponible=true signifie "
                    + "qu'aucune amélioration n'a été trouvée."
    )
    @ApiResponse(responseCode = "200", description = "Résultat de comparaison")
    public ResponseEntity<ComparaisonDto> comparer(
            @PathVariable("utilisateurId") @Positive long utilisateurId,
            @PathVariable("recetteId") @Positive long recetteId,
            @RequestParam("priorite") SelectionneurAlternatives.Priorite priorite) {

        var consultation = service.comparer(
                utilisateurId, recetteId, priorite
        );
        var resultat = consultation.resultat();

        var dto = new ComparaisonDto(
                consultation.mois().toString(),
                resultat.priorite(),
                resultat.critereDisponible(),
                RecetteDto.depuis(resultat.reference()),
                resultat.alternatives().stream()
                        .map(RecetteDto::depuis)
                        .toList()
        );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(dto);
    }

    public record RecettesDto(
            String mois,
            List<RecetteDto> recettes
    ) {
    }

    public record ComparaisonDto(
            String mois,
            SelectionneurAlternatives.Priorite priorite,
            boolean critereDisponible,
            RecetteDto reference,
            List<RecetteDto> alternatives
    ) {
    }

    @JsonInclude(JsonInclude.Include.ALWAYS)
    public record RecetteDto(
            long id,
            String nom,
            BigDecimal carboneKgCo2eParPortion,
            SaisonDto saison
    ) {
        static RecetteDto depuis(SelectionneurAlternatives.Recette recette) {
            return new RecetteDto(
                    recette.id(),
                    recette.nom(),
                    recette.carboneParPortion().orElse(null),
                    SaisonDto.depuis(recette.saison())
            );
        }
    }

    @JsonInclude(JsonInclude.Include.ALWAYS)
    public record SaisonDto(
            CalculateurSaison.StatutResultat statut,
            BigDecimal pourcentage,
            Integer ingredientsDeSaison,
            Integer ingredientsConcernes
    ) {
        static SaisonDto depuis(CalculateurSaison.Resultat resultat) {
            boolean disponible = resultat.statut()
                    == CalculateurSaison.StatutResultat.DISPONIBLE;

            return new SaisonDto(
                    resultat.statut(),
                    resultat.pourcentage().orElse(null),
                    disponible ? resultat.deSaison() : null,
                    disponible ? resultat.concernes() : null
            );
        }
    }
}