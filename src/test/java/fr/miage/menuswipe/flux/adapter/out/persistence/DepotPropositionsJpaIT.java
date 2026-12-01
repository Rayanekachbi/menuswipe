package fr.miage.menuswipe.flux.adapter.out.persistence;

import fr.miage.menuswipe.flux.domain.model.Proposition;
import fr.miage.menuswipe.flux.domain.model.VecteurCaracteristiques;
import jakarta.persistence.PersistenceException;
import java.time.Instant;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataRetrievalFailureException;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({DepotPropositionsJpa.class, FormatPersistanceFlux.class})
class DepotPropositionsJpaIT {

    private static final Instant DATE =
            Instant.parse("2026-12-01T08:00:00Z");

    @Autowired
    private DepotPropositionsJpa depot;

    @Autowired
    private TestEntityManager entites;

    @BeforeEach
    void preparer() {
        sql("insert into utilisateur (id, nom, nb_personnes) "
                + "values (101, 'Test A', 2)");

        sql("insert into utilisateur (id, nom, nb_personnes) "
                + "values (102, 'Test B', 1)");

        sql("insert into recette (id, nom, portions, source) "
                + "values (201, 'Recette A', 2, 'TEST')");

        sql("insert into recette (id, nom, portions, source) "
                + "values (202, 'Recette B', 1, 'TEST')");
    }

    @Test
    void enregistreEtRechargeLaPropositionAvecSonVecteur() {
        Proposition initiale = proposition("1001", "101", "201");

        depot.enregistrer(initiale);
        entites.clear();

        Proposition relue = depot.trouverParId("1001").orElseThrow();

        assertEquals(initiale.propositionId(), relue.propositionId());
        assertEquals(initiale.utilisateurId(), relue.utilisateurId());
        assertEquals(initiale.recetteId(), relue.recetteId());
        assertEquals(DATE, relue.dateProposition());

        assertEquals(
                "ingredients-v1",
                relue.caracteristiques().versionDictionnaire()
        );

        assertArrayEquals(
                initiale.caracteristiques().copieValeurs(),
                relue.caracteristiques().copieValeurs(),
                0.0
        );
    }

    @Test
    void unePropositionInconnueDonneUnResultatVide() {
        assertTrue(depot.trouverParId("9999").isEmpty());
    }

    @Test
    void lesRecettesPresenteesSontDistinctesEtSepareesParUtilisateur() {
        depot.enregistrer(proposition("1001", "101", "201"));
        depot.enregistrer(proposition("1002", "101", "201"));
        depot.enregistrer(proposition("1003", "102", "202"));

        entites.clear();

        assertEquals(
                Set.of("201"),
                depot.trouverRecetteIdsPresentees("101")
        );

        assertEquals(
                Set.of("202"),
                depot.trouverRecetteIdsPresentees("102")
        );
    }

    @Test
    void unUtilisateurSansPropositionDonneUnEnsembleVide() {
        assertTrue(depot.trouverRecetteIdsPresentees("101").isEmpty());
    }

    @Test
    void laBaseRefuseUnUtilisateurInexistant() {
        var erreur = assertThrows(
                PersistenceException.class,
                () -> depot.enregistrer(
                        proposition("1001", "9999", "201")
                )
        );

        assertTrue(
                erreur.getMessage().contains("fk_proposition_utilisateur")
        );
    }

    @Test
    void laBaseRefuseUneRecetteInexistante() {
        var erreur = assertThrows(
                PersistenceException.class,
                () -> depot.enregistrer(
                        proposition("1001", "101", "9999")
                )
        );

        assertTrue(
                erreur.getMessage().contains("fk_proposition_recette")
        );
    }

    @Test
    void uneVersionInconnueEnBaseEstSignalee() {
        depot.enregistrer(proposition("1001", "101", "201"));

        sql("update proposition "
                + "set version_caracteristiques = 2 where id = 1001");

        entites.clear();

        assertThrows(
                DataRetrievalFailureException.class,
                () -> depot.trouverParId("1001")
        );
    }

    private Proposition proposition(
            String id,
            String utilisateurId,
            String recetteId
    ) {
        return new Proposition(
                id,
                utilisateurId,
                recetteId,
                DATE,
                new VecteurCaracteristiques(
                        "ingredients-v1",
                        new double[]{1, 1, 0.5}
                )
        );
    }

    private void sql(String instruction) {
        entites.getEntityManager()
                .createNativeQuery(instruction)
                .executeUpdate();
    }
}