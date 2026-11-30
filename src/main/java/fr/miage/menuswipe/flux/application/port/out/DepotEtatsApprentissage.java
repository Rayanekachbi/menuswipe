package fr.miage.menuswipe.flux.application.port.out;

import fr.miage.menuswipe.flux.domain.model.EtatLinUcb;

import java.util.Optional;

public interface DepotEtatsApprentissage {

    Optional<EtatLinUcb> trouverParUtilisateurId(String utilisateurId);

    void enregistrer(String utilisateurId, EtatLinUcb etat);
}