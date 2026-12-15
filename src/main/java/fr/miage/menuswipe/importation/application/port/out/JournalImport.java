package fr.miage.menuswipe.importation.application.port.out;

import fr.miage.menuswipe.importation.domain.suivi.IssueRecette;

/** Journal du développeur : ce que devient chaque URL, et ce qu'il faut vérifier à la main. */
public interface JournalImport {

    void recette(long importId, String url, IssueRecette issue, String detail);

    /** Rapprochement ambigu, conversion d'unité approchée, ligne illisible. */
    void aVerifier(long importId, String url, String remarque);

    void etiquetageIndisponible(long importId, String raison);

    void importEchoue(long importId, RuntimeException cause);
}
