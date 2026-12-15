package fr.miage.menuswipe.flux.application.service;

import fr.miage.menuswipe.flux.application.port.in.ProposerRecette;
import fr.miage.menuswipe.flux.application.port.out.CatalogueRecettes;
import fr.miage.menuswipe.flux.application.port.out.DepotEtatsApprentissage;
import fr.miage.menuswipe.flux.application.port.out.DepotPropositions;
import fr.miage.menuswipe.flux.application.port.out.DepotReactions;
import fr.miage.menuswipe.flux.application.port.out.GenerateurIdentifiantsPropositions;
import fr.miage.menuswipe.flux.application.port.out.LecteurUtilisateurs;
import fr.miage.menuswipe.flux.domain.algo.ConstructeurCaracteristiques;
import fr.miage.menuswipe.flux.domain.algo.SelectionneurLinUcb;
import fr.miage.menuswipe.flux.domain.exception.RessourceIntrouvableException;
import fr.miage.menuswipe.flux.domain.model.EtatLinUcb;
import fr.miage.menuswipe.flux.domain.model.Proposition;
import fr.miage.menuswipe.flux.domain.model.RecetteCandidate;
import fr.miage.menuswipe.flux.domain.model.RecetteCatalogue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class ServicePropositionRecette implements ProposerRecette {

    private static final Duration PERIODE_CONTEXTE = Duration.ofDays(7);

    private final LecteurUtilisateurs utilisateurs;
    private final CatalogueRecettes catalogue;
    private final DepotPropositions propositions;
    private final DepotReactions reactions;
    private final DepotEtatsApprentissage etats;
    private final GenerateurIdentifiantsPropositions identifiants;
    private final Clock horloge;
    private final ParametresFlux parametres;

    public ServicePropositionRecette(
            LecteurUtilisateurs utilisateurs,
            CatalogueRecettes catalogue,
            DepotPropositions propositions,
            DepotReactions reactions,
            DepotEtatsApprentissage etats,
            GenerateurIdentifiantsPropositions identifiants,
            Clock horloge,
            ParametresFlux parametres
    ) {
        this.utilisateurs = Objects.requireNonNull(utilisateurs);
        this.catalogue = Objects.requireNonNull(catalogue);
        this.propositions = Objects.requireNonNull(propositions);
        this.reactions = Objects.requireNonNull(reactions);
        this.etats = Objects.requireNonNull(etats);
        this.identifiants = Objects.requireNonNull(identifiants);
        this.horloge = Objects.requireNonNull(horloge);
        this.parametres = Objects.requireNonNull(parametres);
    }

    @Override
    public Optional<Proposition> proposer(String utilisateurId) {
        verifierUtilisateur(utilisateurId);

        Instant maintenant = horloge.instant();

        List<RecetteCatalogue> recettes =
                List.copyOf(catalogue.listerRecettes());

        if (recettes.isEmpty()) {
            return Optional.empty();
        }

        Map<String, Instant> dernieresDates =
                reactions.trouverDernieresDatesParRecette(utilisateurId);

        Instant limiteExclusion =
                maintenant.minus(parametres.delaiExclusion());

        List<RecetteCatalogue> eligibles = filtrerRecettes(
                recettes,
                dernieresDates,
                limiteExclusion
        );

        if (eligibles.isEmpty()) {
            return Optional.empty();
        }

        List<String> dictionnaire =
                catalogue.listerIngredientIdsOrdonnes();

        ConstructeurCaracteristiques constructeur =
                new ConstructeurCaracteristiques(
                        parametres.versionCaracteristiques(),
                        dictionnaire
                );

        Set<String> aimeesRecemment =
                reactions.trouverRecetteIdsAimeesEntre(
                        utilisateurId,
                        maintenant.minus(PERIODE_CONTEXTE),
                        maintenant
                );

        Set<String> ingredientsRecents =
                reunirIngredients(recettes, aimeesRecemment);

        List<RecetteCandidate> candidates = new ArrayList<>();

        for (RecetteCatalogue recette : eligibles) {
            candidates.add(new RecetteCandidate(
                    recette.recetteId(),
                    constructeur.construire(
                            recette.ingredientIds(),
                            ingredientsRecents
                    )
            ));
        }

        int dimension = dictionnaire.size() + 2;

        // F4 : un import a pu créer des ingrédients depuis le dernier enregistrement de l'état
        EtatLinUcb etat = etats.trouverParUtilisateurId(utilisateurId)
                .map(enregistre -> enregistre.agrandir(
                        dimension,
                        parametres.lambda()
                ))
                .orElseGet(() -> new EtatLinUcb(
                        parametres.versionCaracteristiques(),
                        dimension,
                        parametres.lambda()
                ));

        SelectionneurLinUcb selectionneur =
                new SelectionneurLinUcb(parametres.alpha());

        RecetteCandidate choisie = selectionneur
                .selectionner(etat, candidates)
                .orElseThrow(() -> new IllegalStateException(
                        "Aucune sélection parmi les candidates."
                ));

        Proposition proposition = new Proposition(
                identifiants.prochainIdentifiant(),
                utilisateurId,
                choisie.recetteId(),
                maintenant,
                choisie.caracteristiques()
        );

        propositions.enregistrer(proposition);

        // Présenter une recette ne produit aucun apprentissage.
        return Optional.of(proposition);
    }

    private void verifierUtilisateur(String utilisateurId) {
        if (utilisateurId == null || utilisateurId.isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant utilisateur est obligatoire."
            );
        }

        if (!utilisateurs.existe(utilisateurId)) {
            throw new RessourceIntrouvableException(
                    "Utilisateur",
                    utilisateurId
            );
        }
    }

    private static List<RecetteCatalogue> filtrerRecettes(
            List<RecetteCatalogue> recettes,
            Map<String, Instant> dernieresDates,
            Instant limiteExclusion
    ) {
        List<RecetteCatalogue> resultat = new ArrayList<>();

        for (RecetteCatalogue recette : recettes) {
            Instant derniereReaction =
                    dernieresDates.get(recette.recetteId());

            boolean delaiEcoule = derniereReaction == null
                    || !derniereReaction.isAfter(limiteExclusion);

            if (!recette.ingredientIds().isEmpty() && delaiEcoule) {
                resultat.add(recette);
            }
        }

        return resultat;
    }

    private static Set<String> reunirIngredients(
            List<RecetteCatalogue> recettes,
            Set<String> recetteIds
    ) {
        Set<String> resultat = new HashSet<>();

        for (RecetteCatalogue recette : recettes) {
            if (recetteIds.contains(recette.recetteId())) {
                resultat.addAll(recette.ingredientIds());
            }
        }

        return resultat;
    }
}