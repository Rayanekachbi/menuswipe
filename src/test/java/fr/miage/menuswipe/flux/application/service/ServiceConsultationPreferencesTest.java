package fr.miage.menuswipe.flux.application.service;

import fr.miage.menuswipe.flux.application.port.out.CatalogueRecettes;
import fr.miage.menuswipe.flux.application.port.out.DepotEtatsApprentissage;
import fr.miage.menuswipe.flux.application.port.out.DepotPropositions;
import fr.miage.menuswipe.flux.application.port.out.DepotReactions;
import fr.miage.menuswipe.flux.application.port.out.LecteurUtilisateurs;
import fr.miage.menuswipe.flux.domain.algo.CalculateurLinUcb;
import fr.miage.menuswipe.flux.domain.exception.RessourceIntrouvableException;
import fr.miage.menuswipe.flux.domain.model.EtatLinUcb;
import fr.miage.menuswipe.flux.domain.model.Proposition;
import fr.miage.menuswipe.flux.domain.model.Reaction;
import fr.miage.menuswipe.flux.domain.model.RecetteCatalogue;
import fr.miage.menuswipe.flux.domain.model.TypeReaction;
import fr.miage.menuswipe.flux.domain.model.VecteurCaracteristiques;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ServiceConsultationPreferencesTest {

    private static final String VERSION =
            "ingredients-lien-semaine-v1";

    private final DonneesMemoire donnees = new DonneesMemoire();

    private final ServiceConsultationPreferences service =
            new ServiceConsultationPreferences(
                    donnees,
                    donnees,
                    donnees,
                    donnees,
                    donnees,
                    VERSION,
                    1.0
            );

    @Test
    void renvoieLesRecettesAimeesDeChaqueUtilisateur() {
        // Le dépôt réalisera la règle de la dernière réaction.
        // Ici, nous vérifions que le service consulte le bon utilisateur.
        donnees.aimees.put("u1", Set.of("r1"));
        donnees.aimees.put("u2", Set.of("r2"));

        assertEquals(
                Set.of("r1"),
                service.trouverRecettesAimees("u1")
        );

        assertEquals(
                Set.of("r2"),
                service.trouverRecettesAimees("u2")
        );
    }

    @Test
    void exclutUneRecettePresenteeMemeSansReaction() {
        donnees.presentees.put("u1", Set.of("r1"));

        assertEquals(
                Set.of("r2", "r3", "r12"),
                service.trouverRecettesJamaisPresentees("u1")
        );

        assertEquals(
                Set.of("r1", "r2", "r3", "r12"),
                service.trouverRecettesJamaisPresentees("u2")
        );
    }

    @Test
    void sansHistoriqueLesUtilitesSontNullesSansEnregistrement() {
        assertEquals(
                Map.of("r1", 0.0, "r2", 0.0),
                service.estimerUtilites("u1", List.of("r1", "r2"))
        );

        assertTrue(donnees.etats.isEmpty());
    }

    @Test
    void leLotChargeUnSeulModeleEtNeutraliseLeContexte() {
        EtatLinUcb etat = new EtatLinUcb(VERSION, 5, 1.0)
                .apresReaction(
                        vecteur(1, 1, 0, 0, 1),
                        TypeReaction.AIME
                );

        donnees.etats.put("u1", etat);

        Map<String, Double> resultat =
                service.estimerUtilites(
                        "u1",
                        List.of("r1", "r2")
                );

        /*
         * Après cet apprentissage :
         * A = I + xxT, b = x et xTx = 3.
         * Donc theta = x / 4.
         *
         * Avec lienSemaine = 0 :
         * r1 donne 2/4 = 0,5 ;
         * r2 donne 1/4 = 0,25.
         */
        assertEquals(0.5, resultat.get("r1"), 1e-12);
        assertEquals(0.25, resultat.get("r2"), 1e-12);

        assertEquals(1, donnees.chargementsEtat);

        // La consultation conserve le modèle initial.
        assertEquals(2.0, etat.coefficientA(0, 0));
        assertEquals(1.0, etat.coefficientB(0));
        assertSame(etat, donnees.etats.get("u1"));

        // Le deuxième utilisateur n'a pas appris.
        assertEquals(
                0.0,
                service.estimerUtilites("u2", List.of("r1")).get("r1")
        );
    }

    @Test
    void borneAUnUneEstimationSuperieureAUn() {
        EtatLinUcb etat = apprendreTroisRecettes(
                TypeReaction.AIME,
                TypeReaction.AIME,
                TypeReaction.PASSE
        );

        donnees.etats.put("u1", etat);

        double estimationBrute = new CalculateurLinUcb(etat, 0)
                .estimerSansLienSemaine(
                        vecteur(1, 1, 1, 0, 0)
                );

        assertTrue(estimationBrute > 1);

        assertEquals(
                1.0,
                service.estimerUtilites("u1", List.of("r12")).get("r12")
        );
    }

    @Test
    void borneAZeroUneEstimationNegative() {
        EtatLinUcb etat = apprendreTroisRecettes(
                TypeReaction.PASSE,
                TypeReaction.PASSE,
                TypeReaction.AIME
        );

        donnees.etats.put("u1", etat);

        double estimationBrute = new CalculateurLinUcb(etat, 0)
                .estimerSansLienSemaine(
                        vecteur(1, 1, 1, 0, 0)
                );

        assertTrue(estimationBrute < 0);

        assertEquals(
                0.0,
                service.estimerUtilites("u1", List.of("r12")).get("r12")
        );
    }

    @Test
    void uneListeVideNeChargePasDeModele() {
        assertEquals(
                Map.of(),
                service.estimerUtilites("u1", List.of())
        );

        assertEquals(0, donnees.chargementsEtat);
    }

    @Test
    void uneRecetteDemandeeDeuxFoisNeProduitQuUneEntree() {
        assertEquals(
                Map.of("r1", 0.0),
                service.estimerUtilites(
                        "u1",
                        List.of("r1", "r1")
                )
        );
    }

    @Test
    void refuseUnUtilisateurAbsentPourChaqueLecture() {
        assertThrows(
                RessourceIntrouvableException.class,
                () -> service.trouverRecettesAimees("absent")
        );

        assertThrows(
                RessourceIntrouvableException.class,
                () -> service.trouverRecettesJamaisPresentees("absent")
        );

        assertThrows(
                RessourceIntrouvableException.class,
                () -> service.estimerUtilites("absent", List.of())
        );
    }

    @Test
    void refuseLesDemandesMalFormees() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.trouverRecettesAimees(" ")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.trouverRecettesJamaisPresentees(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.estimerUtilites("u1", null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.estimerUtilites("u1", List.of(" "))
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.estimerUtilites(
                        "u1",
                        Arrays.asList("r1", null)
                )
        );
    }

    @Test
    void refuseUneRecetteInconnueSansCalculPartiel() {
        assertThrows(
                RessourceIntrouvableException.class,
                () -> service.estimerUtilites(
                        "u1",
                        List.of("r1", "absente")
                )
        );

        assertEquals(0, donnees.chargementsEtat);
    }

    @Test
    void refuseUneRecetteSansIngredient() {
        donnees.recettes.add(recette("vide", Set.of()));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.estimerUtilites("u1", List.of("vide"))
        );
    }

    @Test
    void refuseUneVersionDeModeleIncompatible() {
        donnees.etats.put(
                "u1",
                new EtatLinUcb("ancienne-version", 5, 1.0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.estimerUtilites("u1", List.of("r1"))
        );
    }

    @Test
    void agranditUnEtatEnregistreAvantLaCreationDIngredients() {
        // F4 : l'état ne connaît que 2 des 3 ingrédients ; agrandi, il estime comme un état neuf
        donnees.etats.put(
                "u1",
                new EtatLinUcb(VERSION, 4, 1.0)
        );

        assertEquals(
                service.estimerUtilites("u2", List.of("r1", "r3")),
                service.estimerUtilites("u1", List.of("r1", "r3"))
        );
    }

    @Test
    void refuseUnEtatPlusGrandQueLeCatalogue() {
        // un ingrédient n'est jamais supprimé : un état plus grand que le catalogue est incohérent
        donnees.etats.put(
                "u1",
                new EtatLinUcb(VERSION, 6, 1.0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.estimerUtilites("u1", List.of("r1"))
        );
    }

    @Test
    void neRenvoiePasUneRecetteAimeeMiseDeCote() {
        // F4 : « r-demo » a été aimée, puis rendue inactive ; le catalogue ne la fournit plus
        donnees.aimees.put("u1", Set.of("r1", "r-demo"));

        assertEquals(
                Set.of("r1"),
                service.trouverRecettesAimees("u1")
        );
    }

    @Test
    void refuseUnIngredientAbsentDuDictionnaire() {
        donnees.recettes.add(
                recette("incoherente", Set.of("inconnu"))
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.estimerUtilites(
                        "u1",
                        List.of("incoherente")
                )
        );
    }

    @Test
    void refuseUnIdentifiantDupliqueDansLeCatalogue() {
        donnees.recettes.add(recette("r1", Set.of("2")));

        assertThrows(
                IllegalStateException.class,
                () -> service.estimerUtilites("u1", List.of("r1"))
        );
    }

    @Test
    void leCatalogueVideNeContientAucuneRecetteJamaisPresentee() {
        donnees.recettes.clear();

        assertTrue(
                service.trouverRecettesJamaisPresentees("u1").isEmpty()
        );
    }

    private static VecteurCaracteristiques vecteur(double... valeurs) {
        return new VecteurCaracteristiques(VERSION, valeurs);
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

    private static EtatLinUcb apprendreTroisRecettes(
            TypeReaction premiere,
            TypeReaction deuxieme,
            TypeReaction troisieme
    ) {
        EtatLinUcb etat = new EtatLinUcb(VERSION, 5, 1.0);

        for (int i = 0; i < 20; i++) {
            etat = etat
                    .apresReaction(
                            vecteur(1, 1, 0, 0, 0),
                            premiere
                    )
                    .apresReaction(
                            vecteur(1, 0, 1, 0, 0),
                            deuxieme
                    )
                    .apresReaction(
                            vecteur(1, 0, 0, 1, 0),
                            troisieme
                    );
        }

        return etat;
    }

    /**
     * Adaptateurs de test en mémoire.
     * Toute tentative d'écriture fait échouer le test.
     */
    private static final class DonneesMemoire
            implements LecteurUtilisateurs,
            CatalogueRecettes,
            DepotPropositions,
            DepotReactions,
            DepotEtatsApprentissage {

        private final Map<String, Set<String>> aimees =
                new HashMap<>();

        private final Map<String, Set<String>> presentees =
                new HashMap<>();

        private final Map<String, EtatLinUcb> etats =
                new HashMap<>();

        private final List<RecetteCatalogue> recettes =
                new ArrayList<>(List.of(
                        recette("r1", Set.of("1")),
                        recette("r2", Set.of("2")),
                        recette("r3", Set.of("3")),
                        recette("r12", Set.of("1", "2"))
                ));

        private int chargementsEtat;

        @Override
        public boolean existe(String utilisateurId) {
            return Set.of("u1", "u2").contains(utilisateurId);
        }

        @Override
        public List<String> listerIngredientIdsOrdonnes() {
            return List.of("1", "2", "3");
        }

        @Override
        public List<RecetteCatalogue> listerRecettes() {
            return List.copyOf(recettes);
        }

        @Override
        public Set<String> trouverRecetteIdsPresentees(
                String utilisateurId
        ) {
            return presentees.getOrDefault(utilisateurId, Set.of());
        }

        @Override
        public Set<String> trouverRecetteIdsAimees(
                String utilisateurId
        ) {
            return aimees.getOrDefault(utilisateurId, Set.of());
        }

        @Override
        public Optional<EtatLinUcb> trouverParUtilisateurId(
                String utilisateurId
        ) {
            chargementsEtat++;
            return Optional.ofNullable(etats.get(utilisateurId));
        }

        @Override
        public void enregistrer(Proposition proposition) {
            throw new AssertionError(
                    "La consultation ne doit pas créer de proposition."
            );
        }

        @Override
        public void enregistrer(Reaction reaction) {
            throw new AssertionError(
                    "La consultation ne doit pas créer de réaction."
            );
        }

        @Override
        public void enregistrer(
                String utilisateurId,
                EtatLinUcb etat
        ) {
            throw new AssertionError(
                    "La consultation ne doit pas enregistrer de modèle."
            );
        }

        @Override
        public Optional<Proposition> trouverParId(
                String propositionId
        ) {
            throw new AssertionError(
                    "Lecture individuelle inutile pour cette consultation."
            );
        }

        @Override
        public Optional<Reaction> trouverParPropositionId(
                String propositionId
        ) {
            throw new AssertionError(
                    "Lecture individuelle inutile pour cette consultation."
            );
        }

        @Override
        public Map<String, Instant> trouverDernieresDatesParRecette(
                String utilisateurId
        ) {
            throw new AssertionError(
                    "Le délai d'exclusion de F1 ne s'applique pas ici."
            );
        }

        @Override
        public Set<String> trouverRecetteIdsAimeesEntre(
                String utilisateurId,
                Instant debutInclus,
                Instant finIncluse
        ) {
            throw new AssertionError(
                    "F2 ne doit pas utiliser le contexte récent de F1."
            );
        }
    }
}