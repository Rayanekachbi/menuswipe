package fr.miage.menuswipe.importation.adapter.out.profils;

import fr.miage.menuswipe.flux.application.port.in.ReinitialiserPreferences;
import fr.miage.menuswipe.importation.application.port.out.EffaceurProfils;
import fr.miage.menuswipe.menu.application.port.in.SupprimerMenu;
import java.util.Objects;

/** Passe par les ports des modules flux (F1) et menu (F2), jamais par leurs tables. */
public final class EffaceurProfilsFluxEtMenu implements EffaceurProfils {

    private final ReinitialiserPreferences preferences;
    private final SupprimerMenu menus;

    public EffaceurProfilsFluxEtMenu(ReinitialiserPreferences preferences, SupprimerMenu menus) {
        this.preferences = Objects.requireNonNull(preferences);
        this.menus = Objects.requireNonNull(menus);
    }

    @Override
    public void effacerTous() {
        menus.supprimerTous();
        preferences.reinitialiserTous();
    }
}
