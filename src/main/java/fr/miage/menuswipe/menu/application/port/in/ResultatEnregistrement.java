package fr.miage.menuswipe.menu.application.port.in;

import fr.miage.menuswipe.menu.domain.Menu;
import java.util.Objects;

/** @param cree vrai si l'utilisateur n'avait pas encore de menu, faux si l'ancien a été remplacé */
public record ResultatEnregistrement(Menu menu, boolean cree) {

    public ResultatEnregistrement {
        Objects.requireNonNull(menu, "Le menu est obligatoire.");
    }
}
