package fr.miage.menuswipe.flux.application.port.out;

import fr.miage.menuswipe.flux.domain.model.Reaction;

import java.util.Optional;

public interface DepotReactions {

    Optional<Reaction> trouverParPropositionId(String propositionId);

    void enregistrer(Reaction reaction);
}