package fr.miage.menuswipe.flux.application.port.in;

import fr.miage.menuswipe.flux.domain.model.Proposition;

import java.util.Optional;

public interface ProposerRecette {

    Optional<Proposition> proposer(String utilisateurId);
}