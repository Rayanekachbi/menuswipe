package fr.miage.menuswipe.importation.application.port.in;

import fr.miage.menuswipe.importation.domain.suivi.Import;

/** Suivre un import : statut et compteurs. */
public interface ConsulterImport {

    /** @throws fr.miage.menuswipe.importation.domain.suivi.ImportIntrouvableException si l'import n'existe pas */
    Import consulter(long id);
}
