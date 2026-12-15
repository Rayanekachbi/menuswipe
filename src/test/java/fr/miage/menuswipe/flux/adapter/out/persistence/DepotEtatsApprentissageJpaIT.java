package fr.miage.menuswipe.flux.adapter.out.persistence;

import fr.miage.menuswipe.flux.domain.algo.CalculateurLinUcb;
import fr.miage.menuswipe.flux.domain.model.EtatLinUcb;
import fr.miage.menuswipe.flux.domain.model.TypeReaction;
import fr.miage.menuswipe.flux.domain.model.VecteurCaracteristiques;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({
        DepotEtatsApprentissageJpa.class,
        FormatPersistanceFlux.class
})
class DepotEtatsApprentissageJpaIT {

    private static final VecteurCaracteristiques X =
            new VecteurCaracteristiques(
                    "ingredients-v1",
                    new double[]{1, 1, 0.5}
            );

    @Autowired
    private DepotEtatsApprentissageJpa depot;

    @Autowired
    private TestEntityManager entites;

    @BeforeEach
    void preparer() {
        sql("insert into utilisateur (id, nom, nb_personnes) "
                + "values (101, 'Test A', 2)");

        sql("insert into utilisateur (id, nom, nb_personnes) "
                + "values (102, 'Test B', 1)");
    }

    @Test
    void unUtilisateurSansModeleDonneUnResultatVide() {
        assertTrue(depot.trouverParUtilisateurId("101").isEmpty());
    }

    @Test
    void conserveLeModeleEtSesScoresApresRelectureEnBase() {
        EtatLinUcb initial = new EtatLinUcb("ingredients-v1", 3, 1)
                .apresReaction(X, TypeReaction.AIME)
                .apresReaction(X, TypeReaction.PASSE);

        depot.enregistrer("101", initial);
        entites.clear();

        EtatLinUcb relu = depot.trouverParUtilisateurId("101")
                .orElseThrow();

        assertEquals(
                initial.versionDictionnaire(),
                relu.versionDictionnaire()
        );
        assertEquals(initial.dimension(), relu.dimension());

        for (int i = 0; i < 3; i++) {
            assertEquals(
                    initial.coefficientB(i),
                    relu.coefficientB(i)
            );

            for (int j = 0; j < 3; j++) {
                assertEquals(
                        initial.coefficientA(i, j),
                        relu.coefficientA(i, j)
                );
            }
        }

        assertEquals(
                new CalculateurLinUcb(initial, 1).evaluer(X),
                new CalculateurLinUcb(relu, 1).evaluer(X)
        );

        assertTrue(depot.trouverParUtilisateurId("102").isEmpty());
    }

    @Test
    void metAJourLaMemeLigneEtIncrementeSaRevision() {
        depot.enregistrer(
                "101",
                new EtatLinUcb("ingredients-v1", 3, 1)
        );

        long avant = nombre(
                "select revision from etat_apprentissage "
                        + "where utilisateur_id = 101"
        );

        entites.clear();

        EtatLinUcb appris = depot.trouverParUtilisateurId("101")
                .orElseThrow()
                .apresReaction(X, TypeReaction.AIME);

        depot.enregistrer("101", appris);
        entites.clear();

        assertEquals(
                1L,
                nombre("select count(*) from etat_apprentissage "
                        + "where utilisateur_id = 101")
        );

        assertEquals(
                avant + 1,
                nombre("select revision from etat_apprentissage "
                        + "where utilisateur_id = 101")
        );

        assertEquals(
                1.0,
                depot.trouverParUtilisateurId("101")
                        .orElseThrow()
                        .coefficientB(0)
        );
    }

    @Test
    void laBaseRefuseUnUtilisateurInexistant() {
        var erreur = assertThrows(
                PersistenceException.class,
                () -> depot.enregistrer(
                        "9999",
                        new EtatLinUcb("ingredients-v1", 3, 1)
                )
        );

        assertTrue(
                erreur.getMessage()
                        .contains("fk_etat_apprentissage_utilisateur")
        );
    }

    @Test
    void accepteUnEtatAgranditApresUnImport() {
        depot.enregistrer(
                "101",
                new EtatLinUcb("ingredients-v1", 3, 1)
        );

        entites.clear();

        depot.enregistrer(
                "101",
                new EtatLinUcb("ingredients-v1", 3, 1).agrandir(5, 1)
        );

        entites.flush();
        entites.clear();

        assertEquals(
                5,
                depot.trouverParUtilisateurId("101")
                        .orElseThrow()
                        .dimension()
        );
    }

    @Test
    void refuseUnEtatQuiRetrecit() {
        depot.enregistrer(
                "101",
                new EtatLinUcb("ingredients-v1", 4, 1)
        );

        entites.clear();

        assertThrows(
                DataIntegrityViolationException.class,
                () -> depot.enregistrer(
                        "101",
                        new EtatLinUcb("ingredients-v1", 3, 1)
                )
        );
    }

    private long nombre(String requete) {
        return ((Number) entites.getEntityManager()
                .createNativeQuery(requete)
                .getSingleResult())
                .longValue();
    }

    private void sql(String instruction) {
        entites.getEntityManager()
                .createNativeQuery(instruction)
                .executeUpdate();
    }
}