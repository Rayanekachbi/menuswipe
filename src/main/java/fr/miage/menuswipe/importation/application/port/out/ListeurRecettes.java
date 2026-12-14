package fr.miage.menuswipe.importation.application.port.out;

import fr.miage.menuswipe.importation.domain.SiteSource;
import java.util.List;

/** Liste des recettes d'un site, dans l'ordre où il les publie : une implémentation par site (Strategy). */
public interface ListeurRecettes {

    SiteSource site();

    /**
     * URL absolues des recettes de rang {@code debut} à {@code debut + nombre - 1} ; moins s'il n'y en a plus.
     *
     * @throws fr.miage.menuswipe.importation.domain.PageIndisponibleException si les pages de liste sont illisibles
     */
    List<String> lister(int debut, int nombre);
}
