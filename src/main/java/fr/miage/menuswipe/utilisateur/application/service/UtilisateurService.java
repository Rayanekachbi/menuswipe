package fr.miage.menuswipe.utilisateur.application.service;

import fr.miage.menuswipe.utilisateur.application.port.in.ConsulterUtilisateurs;
import fr.miage.menuswipe.utilisateur.application.port.out.UtilisateurRepository;
import fr.miage.menuswipe.utilisateur.domain.Utilisateur;
import java.util.Objects;
import java.util.Optional;

public final class UtilisateurService implements ConsulterUtilisateurs {

    private final UtilisateurRepository utilisateurs;

    public UtilisateurService(UtilisateurRepository utilisateurs) {
        this.utilisateurs = Objects.requireNonNull(utilisateurs);
    }

    @Override
    public Optional<Utilisateur> trouver(long identifiant) {
        return utilisateurs.trouver(identifiant);
    }
}
