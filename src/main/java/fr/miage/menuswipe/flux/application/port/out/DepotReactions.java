package fr.miage.menuswipe.flux.application.port.out;

import fr.miage.menuswipe.flux.domain.model.Reaction;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public interface DepotReactions {

    Optional<Reaction> trouverParPropositionId(String propositionId);

    void enregistrer(Reaction reaction);

    /**
     * Identifiants distincts des recettes dont la dernière réaction
     * de cet utilisateur est AIME, sur tout son historique.
     * Ensemble vide si aucune recette ne correspond.
     */
    Set<String> trouverRecetteIdsAimees(String utilisateurId);

    /**
     * Date de dernière réaction de cet utilisateur pour chaque recette,
     * que cette réaction soit AIME ou PASSE.
     * Les recettes sans réaction sont absentes du résultat.
     */
    Map<String, Instant> trouverDernieresDatesParRecette(
            String utilisateurId
    );

    /**
     * Identifiants distincts des recettes ayant reçu au moins une réaction
     * AIME de cet utilisateur entre les deux dates, bornes incluses.
     * Ensemble vide si aucune réaction ne correspond.
     */
    Set<String> trouverRecetteIdsAimeesEntre(
            String utilisateurId,
            Instant debutInclus,
            Instant finIncluse
    );
}