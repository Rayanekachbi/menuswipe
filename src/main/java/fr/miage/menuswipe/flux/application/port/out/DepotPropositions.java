package fr.miage.menuswipe.flux.application.port.out;

import fr.miage.menuswipe.flux.domain.model.Proposition;

import java.util.Optional;

public interface DepotPropositions {

    void enregistrer(Proposition proposition);

    Optional<Proposition> trouverParId(String propositionId);
}