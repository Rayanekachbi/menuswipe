package fr.miage.menuswipe.flux.adapter.out.persistence;

import java.sql.DriverManager;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SequencePropositionsIT {

    @Test
    void laMigrationConserveLesPropositionsEtContinueApresLeDernierIdentifiant()
            throws Exception {
        String url = "jdbc:h2:mem:migration_" + UUID.randomUUID()
                + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";

        try (var connexion = DriverManager.getConnection(url, "sa", "");
             var sql = connexion.createStatement()) {

            Flyway.configure()
                    .dataSource(url, "sa", "")
                    .target("5")
                    .load()
                    .migrate();

            sql.executeUpdate("""
                    insert into utilisateur (id, nom, nb_personnes)
                    values (1, 'Test', 2)
                    """);

            sql.executeUpdate("""
                    insert into recette (id, nom, portions, source)
                    values (1, 'Test', 2, 'TEST')
                    """);

            sql.executeUpdate("""
                    insert into proposition (
                        id, utilisateur_id, recette_id, presentee_le,
                        vecteur, version_caracteristiques
                    )
                    values (
                        1234, 1, 1, current_timestamp,
                        ARRAY[1.0, 1.0, 0.0], 1
                    )
                    """);

            Flyway.configure()
                    .dataSource(url, "sa", "")
                    .load()
                    .migrate();

            try (var resultat = sql.executeQuery(
                    "select nextval('flux_proposition_seq')")) {
                assertTrue(resultat.next());
                assertEquals(1235L, resultat.getLong(1));
            }

            sql.executeUpdate("""
                    insert into proposition (
                        utilisateur_id, recette_id, presentee_le,
                        vecteur, version_caracteristiques
                    )
                    values (
                        1, 1, current_timestamp,
                        ARRAY[1.0, 1.0, 0.0], 1
                    )
                    """);

            try (var resultat = sql.executeQuery(
                    "select id from proposition order by id")) {
                assertTrue(resultat.next());
                assertEquals(1234L, resultat.getLong(1));

                assertTrue(resultat.next());
                assertEquals(1236L, resultat.getLong(1));

                assertFalse(resultat.next());
            }
        } finally {
            try (var connexion = DriverManager.getConnection(url, "sa", "");
                 var sql = connexion.createStatement()) {
                sql.execute("SHUTDOWN");
            }
        }
    }
}