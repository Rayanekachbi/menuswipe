package fr.miage.menuswipe.flux.adapter.out.utilisateur;

import fr.miage.menuswipe.flux.application.port.out.LecteurUtilisateurs;
import fr.miage.menuswipe.utilisateur.application.port.in.ConsulterUtilisateurs;
import java.util.Objects;

/** Relie F1 au module utilisateur par son port public. */
public final class LecteurUtilisateursCommun implements LecteurUtilisateurs {

    private final ConsulterUtilisateurs utilisateurs;

    public LecteurUtilisateursCommun(ConsulterUtilisateurs utilisateurs) {
        this.utilisateurs = Objects.requireNonNull(utilisateurs);
    }

    @Override
    public boolean existe(String utilisateurId) {
        if (utilisateurId == null) {
            return false;
        }

        final long identifiant;
        try {
            identifiant = Long.parseLong(utilisateurId);
        } catch (NumberFormatException exception) {
            return false;
        }

        return identifiant > 0 && utilisateurs.trouver(identifiant).isPresent();
    }
}