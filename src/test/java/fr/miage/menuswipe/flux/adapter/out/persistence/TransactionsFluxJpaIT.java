package fr.miage.menuswipe.flux.adapter.out.persistence;

import fr.miage.menuswipe.flux.application.port.out.DepotEtatsApprentissage;
import fr.miage.menuswipe.flux.application.service.ParametresFlux;
import fr.miage.menuswipe.flux.application.service.ServiceEnregistrementReaction;
import fr.miage.menuswipe.flux.domain.model.*;
import fr.miage.menuswipe.utilisateur.adapter.out.persistence.TransactionsUtilisateurJpa;
import java.time.*;
import java.util.Optional;
import java.util.concurrent.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
@Import({
        TransactionsFluxJpa.class,
        TransactionsUtilisateurJpa.class,
        DepotPropositionsJpa.class,
        DepotReactionsJpa.class,
        DepotEtatsApprentissageJpa.class,
        FormatPersistanceFlux.class
})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class TransactionsFluxJpaIT {

    private static final Instant DATE =
            Instant.parse("2026-12-01T08:00:00Z");

    @Autowired
    private JdbcTemplate sql;

    @Autowired
    private TransactionsFluxJpa transactions;

    @Autowired
    private DepotPropositionsJpa propositions;

    @Autowired
    private DepotReactionsJpa reactions;

    @Autowired
    private DepotEtatsApprentissageJpa etats;

    @BeforeEach
    void preparer() {
        sql.update("""
                insert into utilisateur (id, nom, nb_personnes)
                values (901, 'Transaction', 2)
                """);

        sql.update("""
                insert into recette (id, nom, portions, source)
                values (902, 'Transaction', 2, 'TEST')
                """);

        for (String id : new String[]{"9001", "9002"}) {
            propositions.enregistrer(new Proposition(
                    id,
                    "901",
                    "902",
                    DATE,
                    new VecteurCaracteristiques(
                            "ingredients-v1",
                            new double[]{1, 1, 0}
                    )
            ));
        }
    }

    @AfterEach
    void nettoyer() {
        sql.update("""
                delete from reaction
                where proposition_id in (9001, 9002)
                """);

        sql.update("""
                delete from etat_apprentissage
                where utilisateur_id = 901
                """);

        sql.update("""
                delete from proposition
                where id in (9001, 9002)
                """);

        sql.update("delete from recette where id = 902");
        sql.update("delete from utilisateur where id = 901");
    }

    @Test
    void valideLaReactionEtLeModeleEnsemble() {
        Reaction resultat = service(etats).enregistrer(
                "901",
                "9001",
                TypeReaction.AIME
        );

        assertEquals(
                resultat,
                reactions.trouverParPropositionId("9001").orElseThrow()
        );

        verifierEtat(2, 1);
    }

    @Test
    void annuleLaReactionSiLaSauvegardeDuModeleEchoue() {
        DepotEtatsApprentissage depotEnEchec =
                new DepotEtatsApprentissage() {

                    @Override
                    public Optional<EtatLinUcb> trouverParUtilisateurId(
                            String id
                    ) {
                        return etats.trouverParUtilisateurId(id);
                    }

                    @Override
                    public void enregistrer(String id, EtatLinUcb etat) {
                        // Écrit réellement le modèle avant de simuler une panne.
                        etats.enregistrer(id, etat);
                        throw new IllegalStateException("Panne simulée");
                    }
                };

        var erreur = assertThrows(
                IllegalStateException.class,
                () -> service(depotEnEchec).enregistrer(
                        "901",
                        "9001",
                        TypeReaction.AIME
                )
        );

        assertEquals("Panne simulée", erreur.getMessage());
        assertTrue(reactions.trouverParPropositionId("9001").isEmpty());
        assertTrue(etats.trouverParUtilisateurId("901").isEmpty());
    }

    @Test
    void deuxReactionsSimultaneesConserventLesDeuxApprentissages()
            throws Exception {
        executerEnParallele("9001", "9002");

        assertTrue(reactions.trouverParPropositionId("9001").isPresent());
        assertTrue(reactions.trouverParPropositionId("9002").isPresent());

        verifierEtat(3, 2);
    }

    @Test
    void deuxEnvoisSimultanesDeLaMemeReactionApprennentUneSeuleFois()
            throws Exception {
        executerEnParallele("9001", "9001");

        assertEquals(
                1L,
                sql.queryForObject(
                        """
                        select count(*) from reaction
                        where proposition_id = 9001
                        """,
                        Long.class
                )
        );

        verifierEtat(2, 1);
    }

    private ServiceEnregistrementReaction service(
            DepotEtatsApprentissage depot
    ) {
        return new ServiceEnregistrementReaction(
                id -> "901".equals(id),
                propositions,
                reactions,
                depot,
                transactions,
                Clock.fixed(DATE, ZoneOffset.UTC),
                new ParametresFlux(
                        "ingredients-v1",
                        1,
                        1,
                        Duration.ofDays(3)
                )
        );
    }

    private void verifierEtat(double attenduA, double attenduB) {
        EtatLinUcb etat = etats
                .trouverParUtilisateurId("901")
                .orElseThrow();

        assertEquals(attenduA, etat.coefficientA(0, 0));
        assertEquals(attenduB, etat.coefficientB(0));
    }

    private void executerEnParallele(
            String premiere,
            String seconde
    ) throws Exception {
        var service = service(etats);
        var depart = new CountDownLatch(1);
        var prets = new CountDownLatch(2);
        var pool = Executors.newFixedThreadPool(2);

        try {
            Future<Reaction> a = pool.submit(() -> {
                prets.countDown();

                if (!depart.await(10, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Départ absent");
                }

                return service.enregistrer(
                        "901",
                        premiere,
                        TypeReaction.AIME
                );
            });

            Future<Reaction> b = pool.submit(() -> {
                prets.countDown();

                if (!depart.await(10, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Départ absent");
                }

                return service.enregistrer(
                        "901",
                        seconde,
                        TypeReaction.AIME
                );
            });

            assertTrue(prets.await(10, TimeUnit.SECONDS));
            depart.countDown();

            a.get(15, TimeUnit.SECONDS);
            b.get(15, TimeUnit.SECONDS);
        } finally {
            depart.countDown();
            pool.shutdownNow();

            assertTrue(pool.awaitTermination(15, TimeUnit.SECONDS));
        }
    }
}