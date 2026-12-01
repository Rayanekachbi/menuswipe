package fr.miage.menuswipe.utilisateur.application.port.out;

import fr.miage.menuswipe.utilisateur.domain.Utilisateur;
import java.util.Optional;

public interface UtilisateurRepository {

    Optional<Utilisateur> trouver(long identifiant);
}
