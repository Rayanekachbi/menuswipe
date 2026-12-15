package fr.miage.menuswipe.flux.application.service;

import fr.miage.menuswipe.flux.application.port.out.*;
import fr.miage.menuswipe.flux.domain.exception.RessourceIntrouvableException;
import fr.miage.menuswipe.flux.domain.model.*;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ServicePropositionRecetteTest {

    private static final String VERSION =
            "ingredients-lien-semaine-v1";

    private static final Instant MAINTENANT =
            Instant.parse("2026-11-30T12:00:00Z");

    private final DonneesMemoire donnees = new DonneesMemoire();

    private ServicePropositionRecette service(double alpha) {
        return new ServicePropositionRecette(
                donnees,
                donnees,
                donnees,
                donnees,
                donnees,
                donnees,
                Clock.fixed(MAINTENANT, ZoneOffset.UTC),
                new ParametresFlux(
                        VERSION,
                        1.0,
                        alpha,
                        Duration.ofDays(3)
                )
        );
    }

    @Test
    void proposeEtEnregistrePourUnUtilisateurSansHistorique() {
        Proposition resultat =
                service(0).proposer("u1").orElseThrow();

        assertEquals("1001", resultat.propositionId());
        assertEquals("u1", resultat.utilisateurId());
        assertEquals("r1", resultat.recetteId());
        assertEquals(MAINTENANT, resultat.dateProposition());

        assertArrayEquals(
                new double[]{1, 1, 1, 1, 0, 0},
                resultat.caracteristiques().copieValeurs(),
                1e-12
        );

        assertEquals(List.of(resultat), donnees.propositions);
        assertTrue(donnees.etats.isEmpty());
        assertTrue(donnees.historique.isEmpty());
    }

    @Test
    void catalogueVideNeProduitNiPropositionNiIdentifiant() {
        donnees.recettes.clear();

        assertTrue(service(1).proposer("u1").isEmpty());

        verifierAucuneCreation();
    }

    @Test
    void uneRecetteSansIngredientEstExclue() {
        donnees.recettes.clear();
        donnees.recettes.add(recette("vide", Set.of()));

        assertTrue(service(1).proposer("u1").isEmpty());
        verifierAucuneCreation();

        donnees.recettes.add(
                recette("valide", Set.of("1"))
        );

        assertEquals(
                "valide",
                service(0).proposer("u1").orElseThrow().recetteId()
        );
    }

    @Test
    void refuseUnUtilisateurAbsentOuUnIdentifiantVide() {
        assertThrows(
                RessourceIntrouvableException.class,
                () -> service(1).proposer("absent")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service(1).proposer(" ")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service(1).proposer(null)
        );

        verifierAucuneCreation();
    }

    @Test
    void exclutLesReactionsTropRecentesAimeCommePasse() {
        Instant tropRecent =
                MAINTENANT.minus(Duration.ofDays(3)).plusNanos(1);

        donnees.historique.add(
                reponse("u1", "r1", TypeReaction.AIME, tropRecent)
        );

        donnees.historique.add(
                reponse("u1", "r2", TypeReaction.PASSE, tropRecent)
        );

        assertTrue(service(1).proposer("u1").isEmpty());

        verifierAucuneCreation();
    }

    @Test
    void redevientEligibleExactementALaBornePourLesDeuxReactions() {
        donnees.recettes.removeIf(
                r -> !r.recetteId().equals("r1")
        );

        for (TypeReaction type : TypeReaction.values()) {
            donnees.historique.clear();

            donnees.historique.add(reponse(
                    "u1",
                    "r1",
                    type,
                    MAINTENANT.minus(Duration.ofDays(3))
            ));

            assertEquals(
                    "r1",
                    service(0).proposer("u1").orElseThrow().recetteId()
            );
        }
    }

    @Test
    void redevientEligibleApresLeDelai() {
        donnees.historique.add(reponse(
                "u1",
                "r1",
                TypeReaction.PASSE,
                MAINTENANT.minus(Duration.ofDays(3)).minusNanos(1)
        ));

        assertEquals(
                "r1",
                service(0).proposer("u1").orElseThrow().recetteId()
        );
    }

    @Test
    void utiliseLaDerniereDateEtPasLaPremiereReaction() {
        donnees.historique.add(reponse(
                "u1",
                "r1",
                TypeReaction.AIME,
                MAINTENANT.minus(Duration.ofDays(10))
        ));

        donnees.historique.add(
                reponse("u1", "r1", TypeReaction.PASSE, MAINTENANT)
        );

        assertEquals(
                "r2",
                service(0).proposer("u1").orElseThrow().recetteId()
        );
    }

    @Test
    void unePresentationSansReactionNeDeclenchePasLeDelai() {
        assertEquals(
                "r1",
                service(0).proposer("u1").orElseThrow().recetteId()
        );

        assertEquals(
                "r1",
                service(0).proposer("u1").orElseThrow().recetteId()
        );

        assertEquals(2, donnees.propositions.size());

        assertNotEquals(
                donnees.propositions.get(0).propositionId(),
                donnees.propositions.get(1).propositionId()
        );
    }

    @Test
    void calculeDeuxTiersAvecLesIngredientsRecentsSansDoublons() {
        donnees.historique.add(reponse(
                "u1",
                "r1",
                TypeReaction.AIME,
                MAINTENANT.minus(Duration.ofDays(1))
        ));

        donnees.historique.add(reponse(
                "u1",
                "r1",
                TypeReaction.AIME,
                MAINTENANT.minus(Duration.ofDays(2))
        ));

        Proposition resultat =
                service(0).proposer("u1").orElseThrow();

        assertEquals("r2", resultat.recetteId());

        assertEquals(
                2.0 / 3.0,
                resultat.caracteristiques().valeur(5),
                1e-12
        );

        assertEquals(
                MAINTENANT.minus(Duration.ofDays(7)),
                donnees.debutDemande
        );

        assertEquals(MAINTENANT, donnees.finDemandee);
    }

    @Test
    void respecteLesDeuxBornesInclusesDesSeptJours() {
        Instant debut = MAINTENANT.minus(Duration.ofDays(7));

        Instant[] dates = {
                debut.minusNanos(1),
                debut,
                MAINTENANT.minusSeconds(1),
                MAINTENANT,
                MAINTENANT.plusNanos(1)
        };

        double[] attendus = {
                0,
                2.0 / 3,
                2.0 / 3,
                2.0 / 3,
                0
        };

        for (int i = 0; i < dates.length; i++) {
            donnees.historique.clear();

            donnees.historique.add(
                    reponse("u1", "r1", TypeReaction.AIME, dates[i])
            );

            // Bloque r1 pour observer le contexte de r2.
            // PASSE n'ajoute aucun ingrédient au contexte aimé.
            donnees.historique.add(
                    reponse("u1", "r1", TypeReaction.PASSE, MAINTENANT)
            );

            Proposition resultat =
                    service(0).proposer("u1").orElseThrow();

            assertEquals("r2", resultat.recetteId());

            assertEquals(
                    attendus[i],
                    resultat.caracteristiques().valeur(5),
                    1e-12,
                    "Date de réaction testée : " + dates[i]
            );
        }
    }

    @Test
    void uneReactionPasseNeContribuePasAuContexteAime() {
        donnees.historique.add(
                reponse("u1", "r1", TypeReaction.PASSE, MAINTENANT)
        );

        Proposition resultat =
                service(0).proposer("u1").orElseThrow();

        assertEquals("r2", resultat.recetteId());
        assertEquals(0.0, resultat.caracteristiques().valeur(5));
    }

    @Test
    void neMelangePasLesHistoriquesDesUtilisateurs() {
        donnees.historique.add(
                reponse("u2", "r1", TypeReaction.AIME, MAINTENANT)
        );

        Proposition resultat =
                service(0).proposer("u1").orElseThrow();

        assertEquals("r1", resultat.recetteId());
        assertEquals(0.0, resultat.caracteristiques().valeur(5));
    }

    @Test
    void conserveLeBonusPourLeFluxEtNeModifiePasLEtatAppris() {
        EtatLinUcb etat = new EtatLinUcb(VERSION, 6, 1)
                .apresReaction(
                        new VecteurCaracteristiques(
                                VERSION,
                                new double[]{1, 1, 1, 1, 0, 0}
                        ),
                        TypeReaction.AIME
                );

        donnees.etats.put("u1", etat);

        // Sans bonus, la recette apprise a la meilleure estimation.
        assertEquals(
                "r1",
                service(0).proposer("u1").orElseThrow().recetteId()
        );

        // Avec alpha = 1, l'incertitude favorise r2 dans cet exemple.
        assertEquals(
                "r2",
                service(1).proposer("u1").orElseThrow().recetteId()
        );

        assertSame(etat, donnees.etats.get("u1"));
        assertEquals(2.0, etat.coefficientA(0, 0));
        assertEquals(1.0, etat.coefficientB(0));
        assertTrue(donnees.historique.isEmpty());
    }

    @Test
    void refuseUnModeleIncompatibleAvantTouteCreation() {
        donnees.etats.put(
                "u1",
                new EtatLinUcb("ancienne-version", 6, 1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service(1).proposer("u1")
        );

        // F4 : un état plus grand que le catalogue est incohérent, car un ingrédient n'est jamais supprimé
        donnees.etats.put(
                "u1",
                new EtatLinUcb(VERSION, 7, 1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service(1).proposer("u1")
        );

        verifierAucuneCreation();
    }

    @Test
    void agranditUnEtatEnregistreAvantUnImport() {
        // F4 : l'état ne connaît que 3 des 4 ingrédients du catalogue
        donnees.etats.put(
                "u1",
                new EtatLinUcb(VERSION, 5, 1)
        );

        var proposition = service(1).proposer("u1").orElseThrow();

        assertEquals(6, proposition.caracteristiques().dimension());
    }

    @Test
    void refuseUnIngredientInconnuAvantTouteCreation() {
        donnees.recettes.clear();

        donnees.recettes.add(
                recette("r1", Set.of("absent"))
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service(1).proposer("u1")
        );

        verifierAucuneCreation();
    }

    @Test
    void propageUnEchecEnregistrementSansAnnoncerDeSucces() {
        donnees.echecEnregistrement = true;

        assertThrows(
                IllegalStateException.class,
                () -> service(1).proposer("u1")
        );

        assertTrue(donnees.propositions.isEmpty());
        assertTrue(donnees.etats.isEmpty());
    }

    private void verifierAucuneCreation() {
        assertTrue(donnees.propositions.isEmpty());
        assertEquals(0, donnees.identifiantsReserves);
    }

    private static RecetteCatalogue recette(
            String id,
            Set<String> ingredients
    ) {
        return new RecetteCatalogue(
                id,
                "Recette " + id,
                2,
                "DEMO",
                null,
                ingredients
        );
    }

    private static Reponse reponse(
            String utilisateurId,
            String recetteId,
            TypeReaction type,
            Instant date
    ) {
        return new Reponse(utilisateurId, recetteId, type, date);
    }

    private record Reponse(
            String utilisateurId,
            String recetteId,
            TypeReaction type,
            Instant date
    ) {
    }

    private static final class DonneesMemoire
            implements LecteurUtilisateurs,
            CatalogueRecettes,
            DepotPropositions,
            DepotReactions,
            DepotEtatsApprentissage,
            GenerateurIdentifiantsPropositions {

        private final List<RecetteCatalogue> recettes =
                new ArrayList<>(List.of(
                        recette("r1", Set.of("1", "2", "3")),
                        recette("r2", Set.of("1", "2", "4"))
                ));

        private final List<Reponse> historique = new ArrayList<>();

        private final List<Proposition> propositions =
                new ArrayList<>();

        private final Map<String, EtatLinUcb> etats =
                new HashMap<>();

        private Instant debutDemande;
        private Instant finDemandee;
        private int identifiantsReserves;
        private boolean echecEnregistrement;

        @Override
        public boolean existe(String utilisateurId) {
            return Set.of("u1", "u2").contains(utilisateurId);
        }

        @Override
        public List<RecetteCatalogue> listerRecettes() {
            return List.copyOf(recettes);
        }

        @Override
        public List<String> listerIngredientIdsOrdonnes() {
            return List.of("1", "2", "3", "4");
        }

        @Override
        public Map<String, Instant> trouverDernieresDatesParRecette(
                String utilisateurId
        ) {
            Map<String, Instant> resultat = new HashMap<>();

            for (Reponse reponse : historique) {
                if (reponse.utilisateurId().equals(utilisateurId)) {
                    resultat.merge(
                            reponse.recetteId(),
                            reponse.date(),
                            (a, b) -> a.isAfter(b) ? a : b
                    );
                }
            }

            return resultat;
        }

        @Override
        public Set<String> trouverRecetteIdsAimeesEntre(
                String utilisateurId,
                Instant debutInclus,
                Instant finIncluse
        ) {
            debutDemande = debutInclus;
            finDemandee = finIncluse;

            Set<String> resultat = new HashSet<>();

            for (Reponse reponse : historique) {
                if (reponse.utilisateurId().equals(utilisateurId)
                        && reponse.type() == TypeReaction.AIME
                        && !reponse.date().isBefore(debutInclus)
                        && !reponse.date().isAfter(finIncluse)) {
                    resultat.add(reponse.recetteId());
                }
            }

            return resultat;
        }

        @Override
        public Optional<EtatLinUcb> trouverParUtilisateurId(
                String utilisateurId
        ) {
            return Optional.ofNullable(etats.get(utilisateurId));
        }

        @Override
        public String prochainIdentifiant() {
            identifiantsReserves++;

            // Compteur réservé aux tests, pas à la production.
            return Long.toString(1000L + identifiantsReserves);
        }

        @Override
        public void enregistrer(Proposition proposition) {
            if (echecEnregistrement) {
                throw new IllegalStateException("Panne simulée.");
            }

            propositions.add(proposition);
        }

        @Override
        public void enregistrer(Reaction reaction) {
            throw new AssertionError(
                    "Proposer ne doit pas enregistrer de réaction."
            );
        }

        @Override
        public void enregistrer(
                String utilisateurId,
                EtatLinUcb etat
        ) {
            throw new AssertionError(
                    "Proposer ne doit pas modifier l'apprentissage."
            );
        }

        @Override
        public Optional<Proposition> trouverParId(
                String propositionId
        ) {
            throw new AssertionError(
                    "Lecture individuelle inutile pour proposer."
            );
        }

        @Override
        public Optional<Reaction> trouverParPropositionId(
                String propositionId
        ) {
            throw new AssertionError(
                    "Lecture individuelle inutile pour proposer."
            );
        }

        @Override
        public Set<String> trouverRecetteIdsPresentees(
                String utilisateurId
        ) {
            throw new AssertionError(
                    "Le délai dépend des réactions, pas des présentations."
            );
        }

        @Override
        public Set<String> trouverRecetteIdsAimees(
                String utilisateurId
        ) {
            throw new AssertionError(
                    "Le contexte doit être filtré sur les sept derniers jours."
            );
        }
    }
}