package db.migration;

import java.sql.ResultSet;
import java.sql.Statement;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

/** Permet de réserver un identifiant avant l'insertion de la proposition. */
public class V6__sequence_propositions extends BaseJavaMigration {

    @Override
    public void migrate(Context contexte) throws Exception {
        try (Statement sql = contexte.getConnection().createStatement()) {
            long prochain;

            try (ResultSet resultat = sql.executeQuery(
                    "SELECT COALESCE(MAX(id), 0) FROM proposition")) {
                resultat.next();
                prochain = Math.addExact(resultat.getLong(1), 1L);
            }

            sql.execute(
                    "CREATE SEQUENCE flux_proposition_seq START WITH "
                            + prochain
            );

            sql.execute(
                    "ALTER TABLE proposition ALTER COLUMN id DROP IDENTITY"
            );

            sql.execute(
                    "ALTER TABLE proposition ALTER COLUMN id "
                            + "SET DEFAULT nextval('flux_proposition_seq')"
            );
        }
    }
}