package fr.miage.menuswipe.menu.application.service;

import fr.miage.menuswipe.catalogue.application.port.in.ConsulterCatalogue;
import fr.miage.menuswipe.catalogue.domain.Recette;
import fr.miage.menuswipe.menu.domain.UtilisateurInconnuException;
import fr.miage.menuswipe.utilisateur.application.port.in.ConsulterUtilisateurs;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Accès aux modules du socle commun (utilisateurs, catalogue) partagé par les services du menu. */
final class Socle {

    private final ConsulterUtilisateurs utilisateurs;
    private final ConsulterCatalogue catalogue;

    Socle(ConsulterUtilisateurs utilisateurs, ConsulterCatalogue catalogue) {
        this.utilisateurs = Objects.requireNonNull(utilisateurs);
        this.catalogue = Objects.requireNonNull(catalogue);
    }

    void verifierUtilisateur(long utilisateurId) {
        if (utilisateurs.trouver(utilisateurId).isEmpty()) {
            throw new UtilisateurInconnuException(utilisateurId);
        }
    }

    /** Recettes trouvées, par identifiant ; les identifiants inconnus sont absents de la table. */
    Map<Long, Recette> recettesParIdentifiant(Collection<Long> identifiants) {
        return catalogue.recettes(identifiants).stream()
                .collect(Collectors.toMap(Recette::id, Function.identity()));
    }
}
