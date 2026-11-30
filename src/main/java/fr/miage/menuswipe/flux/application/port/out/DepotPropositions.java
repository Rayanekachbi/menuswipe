package fr.miage.menuswipe.flux.application.port.out;

import fr.miage.menuswipe.flux.domain.model.Proposition;

import java.util.Optional;
import java.util.Set;

public interface DepotPropositions {

    void enregistrer(Proposition proposition);

    Optional<Proposition> trouverParId(String propositionId);

    /**
     * Identifiants distincts des recettes déjà proposées à cet utilisateur,
     * avec ou sans réaction. Ensemble vide si aucune proposition.
     */
    Set<String> trouverRecetteIdsPresentees(String utilisateurId);
}