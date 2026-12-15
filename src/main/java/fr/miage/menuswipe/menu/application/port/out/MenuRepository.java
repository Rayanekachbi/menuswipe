package fr.miage.menuswipe.menu.application.port.out;

import fr.miage.menuswipe.menu.domain.Menu;
import java.util.Optional;

public interface MenuRepository {

    Optional<Menu> trouver(long utilisateurId);

    /** Enregistre le menu de l'utilisateur ; renvoie vrai si un menu existant a été remplacé. */
    boolean enregistrer(long utilisateurId, Menu menu);

    /** Supprime le menu de l'utilisateur et ses repas ; sans effet s'il n'en a pas. */
    void supprimer(long utilisateurId);

    void supprimerTous();
}
