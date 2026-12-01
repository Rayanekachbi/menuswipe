package fr.miage.menuswipe.flux.application.port.in;

import fr.miage.menuswipe.flux.domain.model.Proposition;

public interface ConsulterPropositionRecette {

    Proposition consulter(String utilisateurId, String propositionId);
}