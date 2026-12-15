package fr.miage.menuswipe.importation.application.port.out;

import fr.miage.menuswipe.importation.domain.SiteSource;
import fr.miage.menuswipe.importation.domain.suivi.CurseurImport;

public interface DepotCurseurs {

    /** Curseur du site ; au rang 0 si le site n'a jamais été importé. */
    CurseurImport trouver(SiteSource site);

    void enregistrer(CurseurImport curseur);

    /** Ramène tous les sites au rang 0. */
    void supprimerTous();
}
