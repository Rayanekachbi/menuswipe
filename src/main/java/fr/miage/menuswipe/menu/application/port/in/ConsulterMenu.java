package fr.miage.menuswipe.menu.application.port.in;

import fr.miage.menuswipe.menu.domain.ListeCourses;
import fr.miage.menuswipe.menu.domain.MenuDetaille;

public interface ConsulterMenu {

    MenuDetaille menu(long utilisateurId);

    /** Calculée à chaque demande à partir du menu enregistré, donc jamais périmée. */
    ListeCourses listeCourses(long utilisateurId);
}
