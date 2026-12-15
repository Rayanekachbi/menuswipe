package fr.miage.menuswipe.importation.adapter.out.journal;

import fr.miage.menuswipe.importation.application.port.out.JournalImport;
import fr.miage.menuswipe.importation.domain.suivi.IssueRecette;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Rapport détaillé d'un import, destiné au développeur : il est écrit dans les journaux de l'application. */
public final class JournalImportSlf4j implements JournalImport {

    private static final Logger JOURNAL = LoggerFactory.getLogger("menuswipe.import");

    @Override
    public void recette(long importId, String url, IssueRecette issue, String detail) {
        if (issue == IssueRecette.IMPORTEE) {
            JOURNAL.info("import {} : {} {} ({})", importId, issue, surUneLigne(url), surUneLigne(detail));
        } else {
            JOURNAL.warn("import {} : {} {} ({})", importId, issue, surUneLigne(url), surUneLigne(detail));
        }
    }

    @Override
    public void aVerifier(long importId, String url, String remarque) {
        JOURNAL.warn("import {} : à vérifier dans {} : {}", importId, surUneLigne(url), surUneLigne(remarque));
    }

    @Override
    public void etiquetageIndisponible(long importId, String raison) {
        JOURNAL.warn("import {} : étiquetage indisponible, niveaux inconnus ({})", importId, surUneLigne(raison));
    }

    @Override
    public void importEchoue(long importId, RuntimeException cause) {
        JOURNAL.error("import {} échoué", importId, cause);
    }

    /** Ces textes viennent de sites externes : un retour à la ligne y forgerait de fausses lignes de journal. */
    private static String surUneLigne(String texte) {
        return texte == null ? "" : texte.replaceAll("[\\r\\n\\t]+", " ");
    }
}
