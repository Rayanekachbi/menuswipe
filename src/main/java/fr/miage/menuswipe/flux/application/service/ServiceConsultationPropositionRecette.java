package fr.miage.menuswipe.flux.application.service;

import fr.miage.menuswipe.flux.application.port.in.ConsulterPropositionRecette;
import fr.miage.menuswipe.flux.application.port.out.DepotPropositions;
import fr.miage.menuswipe.flux.application.port.out.LecteurUtilisateurs;
import fr.miage.menuswipe.flux.domain.exception.RessourceIntrouvableException;
import fr.miage.menuswipe.flux.domain.model.Proposition;
import java.util.Objects;

public final class ServiceConsultationPropositionRecette
        implements ConsulterPropositionRecette {

    private final LecteurUtilisateurs utilisateurs;
    private final DepotPropositions propositions;

    public ServiceConsultationPropositionRecette(
            LecteurUtilisateurs utilisateurs,
            DepotPropositions propositions
    ) {
        this.utilisateurs = Objects.requireNonNull(utilisateurs);
        this.propositions = Objects.requireNonNull(propositions);
    }

    @Override
    public Proposition consulter(
            String utilisateurId,
            String propositionId
    ) {
        if (utilisateurId == null || utilisateurId.isBlank()
                || propositionId == null || propositionId.isBlank()) {
            throw new IllegalArgumentException(
                    "Les identifiants sont obligatoires."
            );
        }

        if (!utilisateurs.existe(utilisateurId)) {
            throw new RessourceIntrouvableException(
                    "Utilisateur",
                    utilisateurId
            );
        }

        return propositions.trouverParId(propositionId)
                .filter(proposition ->
                        proposition.utilisateurId().equals(utilisateurId))
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Proposition",
                        propositionId
                ));
    }
}