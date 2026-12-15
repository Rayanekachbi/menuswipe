package fr.miage.menuswipe.flux.adapter.in.web;

import fr.miage.menuswipe.catalogue.application.port.in.ConsulterCatalogueFlux;
import fr.miage.menuswipe.flux.application.port.in.ConsulterPropositionRecette;
import fr.miage.menuswipe.flux.application.port.in.EnregistrerReaction;
import fr.miage.menuswipe.flux.application.port.in.ProposerRecette;
import fr.miage.menuswipe.flux.application.port.in.ReinitialiserPreferences;
import fr.miage.menuswipe.flux.domain.model.Proposition;
import fr.miage.menuswipe.flux.domain.model.TypeReaction;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/utilisateurs/{utilisateurId}/propositions")
@Tag(name = "F1 - Flux de recettes")
public class FluxController {

    private final ProposerRecette propositions;
    private final ConsulterPropositionRecette consultation;
    private final EnregistrerReaction reactions;
    private final ConsulterCatalogueFlux catalogue;
    private final ReinitialiserPreferences reinitialisation;

    public FluxController(
            ProposerRecette propositions,
            ConsulterPropositionRecette consultation,
            EnregistrerReaction reactions,
            ConsulterCatalogueFlux catalogue,
            ReinitialiserPreferences reinitialisation
    ) {
        this.propositions = propositions;
        this.consultation = consultation;
        this.reactions = reactions;
        this.catalogue = catalogue;
        this.reinitialisation = reinitialisation;
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Réinitialiser le profil de l'utilisateur",
            description = """
                    F4 : oublie ses propositions, ses réactions et l'apprentissage LinUCB ;
                    le flux repart de zéro. Les recettes ne sont pas touchées, et le menu
                    validé a sa propre route DELETE.
                    """
    )
    public void reinitialiser(
            @PathVariable("utilisateurId") @Positive long utilisateurId
    ) {
        reinitialisation.reinitialiser(Long.toString(utilisateurId));
    }

    @PostMapping
    @Operation(
            summary = "Proposer une recette",
            description = """
                    Crée et conserve une proposition sans modifier le modèle.
                    Renvoie 201 avec la proposition, ou 204 si aucune recette
                    n'est actuellement disponible.
                    """
    )
    public ResponseEntity<PropositionDto> proposer(
            @PathVariable("utilisateurId") @Positive long utilisateurId
    ) {
        var resultat = propositions.proposer(
                Long.toString(utilisateurId)
        );

        if (resultat.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        Proposition proposition = resultat.orElseThrow();

        URI emplacement = URI.create(
                "/api/v1/utilisateurs/" + utilisateurId
                        + "/propositions/" + proposition.propositionId()
        );

        return ResponseEntity.created(emplacement)
                .body(versDto(proposition));
    }

    @GetMapping("/{propositionId}")
    @Operation(summary = "Consulter une proposition de cet utilisateur")
    public PropositionDto consulter(
            @PathVariable("utilisateurId") @Positive long utilisateurId,
            @PathVariable("propositionId") @Positive long propositionId
    ) {
        Proposition proposition = consultation.consulter(
                Long.toString(utilisateurId),
                Long.toString(propositionId)
        );

        return versDto(proposition);
    }

    @PostMapping("/{propositionId}/reactions")
    @Operation(
            summary = "Enregistrer une réaction",
            description = """
                    Accepte AIME ou PASSE.
                    Une répétition identique renvoie la réaction existante
                    sans nouvel apprentissage.
                    Une réaction contradictoire renvoie 409.
                    """
    )
    public ReactionDto reagir(
            @PathVariable("utilisateurId") @Positive long utilisateurId,
            @PathVariable("propositionId") @Positive long propositionId,
            @Valid @RequestBody DemandeReaction demande
    ) {
        var reaction = reactions.enregistrer(
                Long.toString(utilisateurId),
                Long.toString(propositionId),
                demande.type()
        );

        return new ReactionDto(
                reaction.propositionId(),
                reaction.utilisateurId(),
                reaction.type(),
                reaction.dateReaction()
        );
    }

    private PropositionDto versDto(Proposition proposition) {
        // F4 : même inactive, la recette d'une proposition déjà faite reste affichable
        var recette = catalogue.ficheRecette(Long.parseLong(proposition.recetteId()))
                .orElseThrow(() -> new IllegalStateException(
                        "La recette de la proposition est absente du catalogue."
                ));

        return new PropositionDto(
                proposition.propositionId(),
                proposition.utilisateurId(),
                proposition.dateProposition(),
                new RecetteDto(
                        Long.toString(recette.id()),
                        recette.nom(),
                        recette.portions(),
                        recette.source(),
                        recette.url()
                )
        );
    }

    public record DemandeReaction(
            @NotNull TypeReaction type
    ) {
    }

    public record PropositionDto(
            String propositionId,
            String utilisateurId,
            Instant dateProposition,
            RecetteDto recette
    ) {
    }

    public record RecetteDto(
            String recetteId,
            String nom,
            int portions,
            String source,
            String url
    ) {
    }

    public record ReactionDto(
            String propositionId,
            String utilisateurId,
            TypeReaction type,
            Instant dateReaction
    ) {
    }
}