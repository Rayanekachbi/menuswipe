package fr.miage.menuswipe.flux.application.service;

import fr.miage.menuswipe.flux.application.port.out.*;
import fr.miage.menuswipe.flux.domain.exception.ReactionDejaEnregistreeException;
import fr.miage.menuswipe.flux.domain.exception.RessourceIntrouvableException;
import fr.miage.menuswipe.flux.domain.model.*;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

class ServiceEnregistrementReactionTest {

    private static final String VERSION =
            "ingredients-lien-semaine-v1";

    private static final Instant MAINTENANT =
            Instant.parse("2026-11-30T12:00:00Z");

    private final DonneesMemoire donnees = new DonneesMemoire();

    private ServiceEnregistrementReaction service() {
        return service(MAINTENANT, VERSION, 1.0);
    }

    private ServiceEnregistrementReaction service(
            Instant date,
            String version,
            double lambda
    ) {
        return new ServiceEnregistrementReaction(
                donnees,
                donnees,
                donnees,
                donnees,
                donnees,
                Clock.fixed(date, ZoneOffset.UTC),
                new ParametresFlux(
                        version,
                        lambda,
                        1.0,
                        Duration.ofDays(3)
                )
        );
    }

    @Test
    void aimeEnregistreLaReactionEtApprendAvecLeVecteurConserve() {
        Reaction reaction = service().enregistrer(
                "u1", "p1", TypeReaction.AIME
        );

        assertEquals(
                new Reaction("u1", "p1", TypeReaction.AIME, MAINTENANT),
                reaction
        );

        assertSame(reaction, donnees.reactions.get("p1"));

        EtatLinUcb etat = donnees.etats.get("u1");

        assertEquals(2.0, etat.coefficientA(0, 0));
        assertEquals(0.5, etat.coefficientA(0, 2));
        assertEquals(1.25, etat.coefficientA(2, 2));
        assertEquals(1.0, etat.coefficientB(0));
        assertEquals(0.5, etat.coefficientB(2));

        assertEquals(1, donnees.ecrituresReactions);
        assertEquals(1, donnees.ecrituresEtats);
    }

    @Test
    void passeMetAJourAEtLaisseBNul() {
        service().enregistrer("u1", "p1", TypeReaction.PASSE);

        EtatLinUcb etat = donnees.etats.get("u1");

        assertEquals(2.0, etat.coefficientA(0, 0));
        assertEquals(1.25, etat.coefficientA(2, 2));

        for (int i = 0; i < etat.dimension(); i++) {
            assertEquals(0.0, etat.coefficientB(i));
        }
    }

    @Test
    void poursuitUnModeleExistantSansLeReinitialiser() {
        EtatLinUcb precedent = new EtatLinUcb(VERSION, 3, 1)
                .apresReaction(
                        vecteur(VERSION),
                        TypeReaction.AIME
                );

        donnees.etats.put("u1", precedent);

        service().enregistrer("u1", "p1", TypeReaction.PASSE);

        EtatLinUcb resultat = donnees.etats.get("u1");

        assertEquals(3.0, resultat.coefficientA(0, 0));
        assertEquals(1.0, resultat.coefficientB(0));

        // L'ancien objet est immuable.
        assertEquals(2.0, precedent.coefficientA(0, 0));
    }

    @Test
    void uneRepetitionIdentiqueConserveLaDateEtLeModele() {
        Reaction premiere = service().enregistrer(
                "u1", "p1", TypeReaction.AIME
        );

        EtatLinUcb etat = donnees.etats.get("u1");

        Reaction repetition = service(
                MAINTENANT.plusSeconds(60),
                VERSION,
                1
        ).enregistrer("u1", "p1", TypeReaction.AIME);

        assertSame(premiere, repetition);
        assertEquals(MAINTENANT, repetition.dateReaction());
        assertSame(etat, donnees.etats.get("u1"));
        assertEquals(1, donnees.ecrituresReactions);
        assertEquals(1, donnees.ecrituresEtats);
    }

    @Test
    void refuseUneReponseContradictoireSansModifierLaPremiere() {
        Reaction premiere = service().enregistrer(
                "u1", "p1", TypeReaction.AIME
        );

        EtatLinUcb etat = donnees.etats.get("u1");

        assertThrows(
                ReactionDejaEnregistreeException.class,
                () -> service().enregistrer(
                        "u1", "p1", TypeReaction.PASSE
                )
        );

        assertSame(premiere, donnees.reactions.get("p1"));
        assertSame(etat, donnees.etats.get("u1"));
        assertEquals(1, donnees.ecrituresReactions);
        assertEquals(1, donnees.ecrituresEtats);
    }

    @Test
    void refuseUnUtilisateurInconnu() {
        assertThrows(
                RessourceIntrouvableException.class,
                () -> service().enregistrer(
                        "absent", "p1", TypeReaction.AIME
                )
        );

        verifierAucuneEcriture();
    }

    @Test
    void refuseUnePropositionAbsenteOuAppartenantAUnAutreUtilisateur() {
        assertThrows(
                RessourceIntrouvableException.class,
                () -> service().enregistrer(
                        "u1", "absente", TypeReaction.AIME
                )
        );

        assertThrows(
                RessourceIntrouvableException.class,
                () -> service().enregistrer(
                        "u2", "p1", TypeReaction.AIME
                )
        );

        verifierAucuneEcriture();
    }

    @Test
    void refuseLesEntreesInvalidesAvantLaTransaction() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service().enregistrer(
                        null, "p1", TypeReaction.AIME
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service().enregistrer(
                        " ", "p1", TypeReaction.AIME
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service().enregistrer(
                        "u1", " ", TypeReaction.AIME
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service().enregistrer(
                        "u1", null, TypeReaction.AIME
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service().enregistrer("u1", "p1", null)
        );

        assertEquals(0, donnees.transactionsExecutees);
        verifierAucuneEcriture();
    }

    @Test
    void refuseUneAncienneVersionDePropositionAvantTouteEcriture() {
        donnees.propositions.put(
                "p1",
                proposition("p1", "u1", "ancienne-version")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service().enregistrer(
                        "u1", "p1", TypeReaction.AIME
                )
        );

        verifierAucuneEcriture();
    }

    @Test
    void refuseUneVersionDeModeleIncompatibleSansLeModifier() {
        EtatLinUcb ancien =
                new EtatLinUcb("ancienne-version", 3, 1);

        donnees.etats.put("u1", ancien);

        assertThrows(
                IllegalArgumentException.class,
                () -> service().enregistrer(
                        "u1", "p1", TypeReaction.AIME
                )
        );

        assertSame(ancien, donnees.etats.get("u1"));
        verifierAucuneEcriture();
    }

    @Test
    void agranditLeVecteurDUnePropositionAnterieureAUnImport() {
        // F4 : l'état connaît deux ingrédients, la proposition date d'avant la création du second
        donnees.etats.put("u1", new EtatLinUcb(VERSION, 4, 1));

        service().enregistrer("u1", "p1", TypeReaction.AIME);

        // vecteur agrandi : [1, 1, 0, 0.5] ; le nouvel ingrédient n'apprend rien
        EtatLinUcb etat = donnees.etats.get("u1");

        assertEquals(4, etat.dimension());
        assertEquals(2.0, etat.coefficientA(1, 1));
        assertEquals(1.0, etat.coefficientA(2, 2));
        assertEquals(0.0, etat.coefficientA(1, 2));
        assertEquals(1.25, etat.coefficientA(3, 3));
        assertEquals(0.0, etat.coefficientB(2));
        assertEquals(0.5, etat.coefficientB(3));
    }

    @Test
    void agranditLEtatEnregistreAvantUnImport() {
        // F4 : l'état a appris avant l'import, la proposition est postérieure et compte un ingrédient de plus
        EtatLinUcb ancien = new EtatLinUcb(VERSION, 3, 1)
                .apresReaction(vecteur(VERSION), TypeReaction.AIME);
        donnees.etats.put("u1", ancien);
        donnees.propositions.put("p1", new Proposition(
                "p1", "u1", "r1", MAINTENANT.minusSeconds(60),
                new VecteurCaracteristiques(VERSION, new double[]{1, 0, 1, 0})));

        service().enregistrer("u1", "p1", TypeReaction.PASSE);

        EtatLinUcb etat = donnees.etats.get("u1");

        assertEquals(4, etat.dimension());
        // appris avant l'import : conservé, le lien avec la semaine passe en dernière case
        assertEquals(2.0, etat.coefficientA(1, 1));
        assertEquals(1.0, etat.coefficientB(1));
        assertEquals(1.25, etat.coefficientA(3, 3));
        assertEquals(0.5, etat.coefficientB(3));
        // appris après : le nouvel ingrédient, vu une fois, sans récompense
        assertEquals(2.0, etat.coefficientA(2, 2));
        assertEquals(0.0, etat.coefficientB(2));
        assertEquals(3.0, etat.coefficientA(0, 0));
    }

    @Test
    void initialiseLeModeleAvecLeLambdaConfigure() {
        service(MAINTENANT, VERSION, 2)
                .enregistrer("u1", "p1", TypeReaction.AIME);

        assertEquals(
                3.0,
                donnees.etats.get("u1").coefficientA(0, 0)
        );
    }

    @Test
    void unEchecReactionAnnuleLesDonneesDeLaTransactionSimulee() {
        donnees.echecReaction = true;

        assertThrows(
                IllegalStateException.class,
                () -> service().enregistrer(
                        "u1", "p1", TypeReaction.AIME
                )
        );

        assertTrue(donnees.reactions.isEmpty());
        assertTrue(donnees.etats.isEmpty());
        assertEquals(0, donnees.ecrituresEtats);
    }

    @Test
    void unEchecModeleAnnuleAussiLaReactionDansLaTransactionSimulee() {
        EtatLinUcb precedent = new EtatLinUcb(VERSION, 3, 1);

        donnees.etats.put("u1", precedent);
        donnees.echecEtat = true;

        assertThrows(
                IllegalStateException.class,
                () -> service().enregistrer(
                        "u1", "p1", TypeReaction.AIME
                )
        );

        assertTrue(donnees.reactions.isEmpty());
        assertSame(precedent, donnees.etats.get("u1"));

        // Les deux écritures ont été tentées, puis annulées.
        assertEquals(1, donnees.ecrituresReactions);
        assertEquals(1, donnees.ecrituresEtats);
    }

    @Test
    void deuxRepetitionsConcurrentesApprennentUneSeuleFoisAvecLePortSerialise()
            throws Exception {

        List<Reaction> resultats = executerEnParallele(
                () -> service().enregistrer(
                        "u1", "p1", TypeReaction.AIME
                ),
                () -> service().enregistrer(
                        "u1", "p1", TypeReaction.AIME
                )
        );

        assertEquals(resultats.get(0), resultats.get(1));
        assertEquals(1, donnees.reactions.size());
        assertEquals(1, donnees.ecrituresEtats);

        assertEquals(
                2.0,
                donnees.etats.get("u1").coefficientA(0, 0)
        );
    }

    @Test
    void deuxPropositionsConcurrentesConserventLesDeuxApprentissagesAvecLePortSerialise()
            throws Exception {

        executerEnParallele(
                () -> service().enregistrer(
                        "u1", "p1", TypeReaction.AIME
                ),
                () -> service().enregistrer(
                        "u1", "p2", TypeReaction.PASSE
                )
        );

        assertEquals(2, donnees.reactions.size());
        assertEquals(2, donnees.ecrituresEtats);

        assertEquals(
                3.0,
                donnees.etats.get("u1").coefficientA(0, 0)
        );

        assertEquals(
                1.0,
                donnees.etats.get("u1").coefficientB(0)
        );
    }

    @Test
    void neModifiePasLeModeleDUnAutreUtilisateur() {
        EtatLinUcb autre = new EtatLinUcb(VERSION, 3, 1);

        donnees.etats.put("u2", autre);

        service().enregistrer("u1", "p1", TypeReaction.AIME);

        assertSame(autre, donnees.etats.get("u2"));
        assertEquals(1.0, autre.coefficientA(0, 0));
        assertEquals(0.0, autre.coefficientB(0));
    }

    @Test
    void uneRepetitionDejaAccepteeResteUneLectureApresChangementDeVersion() {
        Reaction premiere = service().enregistrer(
                "u1", "p1", TypeReaction.AIME
        );

        assertSame(
                premiere,
                service(
                        MAINTENANT.plusSeconds(60),
                        "version-2",
                        1
                ).enregistrer("u1", "p1", TypeReaction.AIME)
        );

        assertEquals(1, donnees.ecrituresEtats);
    }

    private void verifierAucuneEcriture() {
        assertTrue(donnees.reactions.isEmpty());
        assertEquals(0, donnees.ecrituresReactions);
        assertEquals(0, donnees.ecrituresEtats);
    }

    private static VecteurCaracteristiques vecteur(String version) {
        return new VecteurCaracteristiques(
                version,
                new double[]{1, 1, 0.5}
        );
    }

    private static Proposition proposition(
            String id,
            String utilisateurId,
            String version
    ) {
        return new Proposition(
                id,
                utilisateurId,
                "r1",
                MAINTENANT.minusSeconds(60),
                vecteur(version)
        );
    }

    private static List<Reaction> executerEnParallele(
            Callable<Reaction> premiere,
            Callable<Reaction> deuxieme
    ) throws Exception {

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch depart = new CountDownLatch(1);

        try {
            Future<Reaction> a = executor.submit(() -> {
                depart.await();
                return premiere.call();
            });

            Future<Reaction> b = executor.submit(() -> {
                depart.await();
                return deuxieme.call();
            });

            depart.countDown();

            return List.of(
                    a.get(5, TimeUnit.SECONDS),
                    b.get(5, TimeUnit.SECONDS)
            );
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * Simulation en mémoire.
     * Elle ne remplace pas les futurs tests PostgreSQL.
     */
    private static final class DonneesMemoire
            implements LecteurUtilisateurs,
            DepotPropositions,
            DepotReactions,
            DepotEtatsApprentissage,
            TransactionsFlux {

        private final Map<String, Proposition> propositions =
                new HashMap<>(Map.of(
                        "p1", proposition("p1", "u1", VERSION),
                        "p2", proposition("p2", "u1", VERSION)
                ));

        private final Map<String, Reaction> reactions =
                new HashMap<>();

        private final Map<String, EtatLinUcb> etats =
                new HashMap<>();

        private boolean transactionActive;
        private boolean echecReaction;
        private boolean echecEtat;

        private int ecrituresReactions;
        private int ecrituresEtats;
        private int transactionsExecutees;

        @Override
        public synchronized <T> T executerPourUtilisateur(
                String utilisateurId,
                Supplier<T> action
        ) {
            Map<String, Reaction> reactionsAvant =
                    new HashMap<>(reactions);

            Map<String, EtatLinUcb> etatsAvant =
                    new HashMap<>(etats);

            transactionsExecutees++;
            transactionActive = true;

            try {
                return action.get();
            } catch (RuntimeException | Error e) {
                reactions.clear();
                reactions.putAll(reactionsAvant);

                etats.clear();
                etats.putAll(etatsAvant);

                throw e;
            } finally {
                transactionActive = false;
            }
        }

        private void verifierTransaction() {
            assertTrue(
                    transactionActive,
                    "Les accès doivent être dans la transaction."
            );
        }

        @Override
        public boolean existe(String utilisateurId) {
            verifierTransaction();
            return Set.of("u1", "u2").contains(utilisateurId);
        }

        @Override
        public Optional<Proposition> trouverParId(
                String propositionId
        ) {
            verifierTransaction();
            return Optional.ofNullable(propositions.get(propositionId));
        }

        @Override
        public Optional<Reaction> trouverParPropositionId(
                String propositionId
        ) {
            verifierTransaction();
            return Optional.ofNullable(reactions.get(propositionId));
        }

        @Override
        public Optional<EtatLinUcb> trouverParUtilisateurId(
                String utilisateurId
        ) {
            verifierTransaction();
            return Optional.ofNullable(etats.get(utilisateurId));
        }

        @Override
        public void enregistrer(Reaction reaction) {
            verifierTransaction();

            assertFalse(
                    reactions.containsKey(reaction.propositionId())
            );

            ecrituresReactions++;

            reactions.put(
                    reaction.propositionId(),
                    reaction
            );

            if (echecReaction) {
                throw new IllegalStateException(
                        "Échec simulé de la réaction."
                );
            }
        }

        @Override
        public void enregistrer(
                String utilisateurId,
                EtatLinUcb etat
        ) {
            verifierTransaction();

            ecrituresEtats++;
            etats.put(utilisateurId, etat);

            if (echecEtat) {
                throw new IllegalStateException(
                        "Échec simulé du modèle."
                );
            }
        }

        @Override
        public void enregistrer(Proposition proposition) {
            throw new AssertionError(
                    "Réagir ne doit pas créer de proposition."
            );
        }

        @Override
        public Set<String> trouverRecetteIdsPresentees(
                String utilisateurId
        ) {
            throw new AssertionError(
                    "Lecture inutile pour enregistrer une réaction."
            );
        }

        @Override
        public Set<String> trouverRecetteIdsAimees(
                String utilisateurId
        ) {
            throw new AssertionError(
                    "Le vecteur est déjà conservé dans la proposition."
            );
        }

        @Override
        public Map<String, Instant> trouverDernieresDatesParRecette(
                String utilisateurId
        ) {
            throw new AssertionError(
                    "Le délai du flux ne bloque pas une réponse "
                            + "à une proposition."
            );
        }

        @Override
        public Set<String> trouverRecetteIdsAimeesEntre(
                String utilisateurId,
                Instant debutInclus,
                Instant finIncluse
        ) {
            throw new AssertionError(
                    "Le contexte ne doit pas être recalculé "
                            + "à la réaction."
            );
        }
    }
}