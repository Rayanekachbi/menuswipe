package fr.miage.menuswipe.utilisateur.adapter.out.persistence;

import fr.miage.menuswipe.utilisateur.application.port.out.UtilisateurRepository;
import fr.miage.menuswipe.utilisateur.domain.Utilisateur;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class UtilisateurPersistance implements UtilisateurRepository {

    private final UtilisateurJpaRepository utilisateurs;

    UtilisateurPersistance(UtilisateurJpaRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Utilisateur> trouver(long identifiant) {
        return utilisateurs.findById(identifiant)
                .map(u -> new Utilisateur(u.getId(), u.getNom(), u.getNombrePersonnes()));
    }
}
