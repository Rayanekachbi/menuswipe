package fr.miage.menuswipe.catalogue.adapter.out.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.OptionalInt;

/** Lecture des colonnes facultatives : JDBC renvoie 0 pour un entier NULL, il faut le distinguer. */
final class ColonnesSql {

    private ColonnesSql() {
    }

    static OptionalInt entierFacultatif(ResultSet ligne, String colonne) throws SQLException {
        int valeur = ligne.getInt(colonne);
        return ligne.wasNull() ? OptionalInt.empty() : OptionalInt.of(valeur);
    }

    static Integer valeurOuNull(OptionalInt valeur) {
        return valeur.isPresent() ? valeur.getAsInt() : null;
    }
}
