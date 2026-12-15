package fr.miage.menuswipe.importation.domain.suivi;

import java.util.Objects;

/** Compteurs d'un import : chaque URL traitée compte dans exactement un compteur. */
public record RapportImport(int importees, int doublons, int rejetees, int erreurs) {

    public RapportImport {
        if (importees < 0 || doublons < 0 || rejetees < 0 || erreurs < 0) {
            throw new IllegalArgumentException("Les compteurs d'un import sont positifs ou nuls.");
        }
    }

    public static RapportImport vide() {
        return new RapportImport(0, 0, 0, 0);
    }

    public RapportImport avec(IssueRecette issue) {
        return switch (Objects.requireNonNull(issue)) {
            case IMPORTEE -> new RapportImport(importees + 1, doublons, rejetees, erreurs);
            case DOUBLON -> new RapportImport(importees, doublons + 1, rejetees, erreurs);
            case REJETEE -> new RapportImport(importees, doublons, rejetees + 1, erreurs);
            case ERREUR -> new RapportImport(importees, doublons, rejetees, erreurs + 1);
        };
    }

    public int traitees() {
        return importees + doublons + rejetees + erreurs;
    }
}
