package fr.miage.menuswipe.utilisateur.application.port.in;

import fr.miage.menuswipe.utilisateur.domain.Utilisateur;
import java.util.Optional;

/** Lecture des utilisateurs, utilisée par les autres modules. */
public interface ConsulterUtilisateurs {

    Optional<Utilisateur> trouver(long identifiant);
}
