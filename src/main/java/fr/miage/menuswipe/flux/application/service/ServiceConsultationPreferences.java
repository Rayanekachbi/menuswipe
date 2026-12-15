package fr.miage.menuswipe.flux.application.service;

import fr.miage.menuswipe.flux.application.port.in.ConsulterPreferencesRecettes;
import fr.miage.menuswipe.flux.application.port.out.CatalogueRecettes;
import fr.miage.menuswipe.flux.application.port.out.DepotEtatsApprentissage;
import fr.miage.menuswipe.flux.application.port.out.DepotPropositions;
import fr.miage.menuswipe.flux.application.port.out.DepotReactions;
import fr.miage.menuswipe.flux.application.port.out.LecteurUtilisateurs;
import fr.miage.menuswipe.flux.domain.algo.CalculateurLinUcb;
import fr.miage.menuswipe.flux.domain.algo.ConstructeurCaracteristiques;
import fr.miage.menuswipe.flux.domain.exception.RessourceIntrouvableException;
import fr.miage.menuswipe.flux.domain.model.EtatLinUcb;
import fr.miage.menuswipe.flux.domain.model.RecetteCatalogue;
import fr.miage.menuswipe.flux.domain.model.VecteurCaracteristiques;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Lectures de F1 destinées à F2.
 * Ce service ne réalise aucune écriture.
 */
public final class ServiceConsultationPreferences
        implements ConsulterPreferencesRecettes {

    private final LecteurUtilisateurs utilisateurs;
    private final CatalogueRecettes catalogue;
    private final DepotPropositions propositions;
    private final DepotReactions reactions;
    private final DepotEtatsApprentissage etats;
    private final String versionCaracteristiques;
    private final double lambda;

    public ServiceConsultationPreferences(
            LecteurUtilisateurs utilisateurs,
            CatalogueRecettes catalogue,
            DepotPropositions propositions,
            DepotReactions reactions,
            DepotEtatsApprentissage etats,
            String versionCaracteristiques,
            double lambda
    ) {
        this.utilisateurs = Objects.requireNonNull(utilisateurs);
        this.catalogue = Objects.requireNonNull(catalogue);
        this.propositions = Objects.requireNonNull(propositions);
        this.reactions = Objects.requireNonNull(reactions);
        this.etats = Objects.requireNonNull(etats);

        verifierIdentifiant(versionCaracteristiques);

        if (!Double.isFinite(lambda) || lambda <= 0) {
            throw new IllegalArgumentException(
                    "Lambda doit être fini et strictement positif."
            );
        }

        this.versionCaracteristiques = versionCaracteristiques;
        this.lambda = lambda;
    }

    @Override
    public Set<String> trouverRecettesAimees(String utilisateurId) {
        verifierUtilisateur(utilisateurId);

        // Le dépôt applique la règle « dernière réaction = AIME ».
        Set<String> resultat = new HashSet<>(
                reactions.trouverRecetteIdsAimees(utilisateurId)
        );

        // F4 : une recette aimée puis mise de côté (inactive) n'est plus proposée à F2.
        resultat.retainAll(identifiantsRecettesProposables());

        return Set.copyOf(resultat);
    }

    @Override
    public Set<String> trouverRecettesJamaisPresentees(
            String utilisateurId
    ) {
        verifierUtilisateur(utilisateurId);

        Set<String> resultat = identifiantsRecettesProposables();

        resultat.removeAll(
                propositions.trouverRecetteIdsPresentees(utilisateurId)
        );

        return Set.copyOf(resultat);
    }

    @Override
    public Map<String, Double> estimerUtilites(
            String utilisateurId,
            List<String> recetteIds
    ) {
        verifierUtilisateur(utilisateurId);

        Set<String> demandes = verifierDemandes(recetteIds);

        if (demandes.isEmpty()) {
            return Map.of();
        }

        Map<String, RecetteCatalogue> recettes = indexerCatalogue();
        verifierRecettesConnues(demandes, recettes);

        List<String> ingredients =
                catalogue.listerIngredientIdsOrdonnes();

        ConstructeurCaracteristiques constructeur =
                new ConstructeurCaracteristiques(
                        versionCaracteristiques,
                        ingredients
                );

        int dimension = ingredients.size() + 2;

        // F4 : un import a pu créer des ingrédients depuis le dernier enregistrement de l'état
        EtatLinUcb etat = etats.trouverParUtilisateurId(utilisateurId)
                .map(enregistre -> enregistre.agrandir(dimension, lambda))
                .orElseGet(() -> new EtatLinUcb(
                        versionCaracteristiques,
                        dimension,
                        lambda
                ));

        // Une seule factorisation pour toutes les recettes demandées.
        CalculateurLinUcb calculateur =
                new CalculateurLinUcb(etat, 0.0);

        Map<String, Double> resultat = new HashMap<>();

        for (String recetteId : demandes) {
            VecteurCaracteristiques vecteur = constructeur.construire(
                    recettes.get(recetteId).ingredientIds(),
                    Set.of()
            );

            double estimation =
                    calculateur.estimerSansLienSemaine(vecteur);

            if (!Double.isFinite(estimation)) {
                throw new ArithmeticException(
                        "L'estimation doit être finie."
                );
            }

            double utilite = Math.max(0.0, Math.min(1.0, estimation));
            resultat.put(recetteId, utilite);
        }

        // Un éventuel état initial reste en mémoire : aucune sauvegarde.
        return Map.copyOf(resultat);
    }

    /** Le catalogue ne fournit que les recettes actives (F4). */
    private Set<String> identifiantsRecettesProposables() {
        Set<String> resultat = new HashSet<>();

        for (RecetteCatalogue recette : catalogue.listerRecettes()) {
            resultat.add(recette.recetteId());
        }

        return resultat;
    }

    private void verifierUtilisateur(String utilisateurId) {
        verifierIdentifiant(utilisateurId);

        if (!utilisateurs.existe(utilisateurId)) {
            throw new RessourceIntrouvableException(
                    "Utilisateur",
                    utilisateurId
            );
        }
    }

    private static Set<String> verifierDemandes(
            List<String> recetteIds
    ) {
        if (recetteIds == null) {
            throw new IllegalArgumentException(
                    "La liste des recettes est obligatoire."
            );
        }

        Set<String> resultat = new LinkedHashSet<>();

        for (String recetteId : recetteIds) {
            verifierIdentifiant(recetteId);
            resultat.add(recetteId);
        }

        return resultat;
    }

    private Map<String, RecetteCatalogue> indexerCatalogue() {
        Map<String, RecetteCatalogue> resultat = new HashMap<>();

        for (RecetteCatalogue recette : catalogue.listerRecettes()) {
            if (resultat.putIfAbsent(
                    recette.recetteId(),
                    recette
            ) != null) {
                throw new IllegalStateException(
                        "Identifiant de recette dupliqué dans le catalogue."
                );
            }
        }

        return resultat;
    }

    private static void verifierRecettesConnues(
            Set<String> demandes,
            Map<String, RecetteCatalogue> recettes
    ) {
        for (String recetteId : demandes) {
            if (!recettes.containsKey(recetteId)) {
                throw new RessourceIntrouvableException(
                        "Recette",
                        recetteId
                );
            }

            if (recettes.get(recetteId).ingredientIds().isEmpty()) {
                throw new IllegalArgumentException(
                        "La recette " + recetteId
                                + " ne contient aucun ingrédient."
                );
            }
        }
    }

    private static void verifierIdentifiant(String identifiant) {
        if (identifiant == null || identifiant.isBlank()) {
            throw new IllegalArgumentException(
                    "Un identifiant non vide est obligatoire."
            );
        }
    }
}