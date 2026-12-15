package fr.miage.menuswipe.flux.application.service;

import fr.miage.menuswipe.flux.application.port.in.EnregistrerReaction;
import fr.miage.menuswipe.flux.application.port.out.DepotEtatsApprentissage;
import fr.miage.menuswipe.flux.application.port.out.DepotPropositions;
import fr.miage.menuswipe.flux.application.port.out.DepotReactions;
import fr.miage.menuswipe.flux.application.port.out.LecteurUtilisateurs;
import fr.miage.menuswipe.flux.application.port.out.TransactionsFlux;
import fr.miage.menuswipe.flux.domain.exception.ReactionDejaEnregistreeException;
import fr.miage.menuswipe.flux.domain.exception.RessourceIntrouvableException;
import fr.miage.menuswipe.flux.domain.model.EtatLinUcb;
import fr.miage.menuswipe.flux.domain.model.Proposition;
import fr.miage.menuswipe.flux.domain.model.Reaction;
import fr.miage.menuswipe.flux.domain.model.TypeReaction;
import fr.miage.menuswipe.flux.domain.model.VecteurCaracteristiques;

import java.time.Clock;
import java.util.Objects;
import java.util.Optional;

public final class ServiceEnregistrementReaction
        implements EnregistrerReaction {

    private final LecteurUtilisateurs utilisateurs;
    private final DepotPropositions propositions;
    private final DepotReactions reactions;
    private final DepotEtatsApprentissage etats;
    private final TransactionsFlux transactions;
    private final Clock horloge;
    private final ParametresFlux parametres;

    public ServiceEnregistrementReaction(
            LecteurUtilisateurs utilisateurs,
            DepotPropositions propositions,
            DepotReactions reactions,
            DepotEtatsApprentissage etats,
            TransactionsFlux transactions,
            Clock horloge,
            ParametresFlux parametres
    ) {
        this.utilisateurs = Objects.requireNonNull(utilisateurs);
        this.propositions = Objects.requireNonNull(propositions);
        this.reactions = Objects.requireNonNull(reactions);
        this.etats = Objects.requireNonNull(etats);
        this.transactions = Objects.requireNonNull(transactions);
        this.horloge = Objects.requireNonNull(horloge);
        this.parametres = Objects.requireNonNull(parametres);
    }

    @Override
    public Reaction enregistrer(
            String utilisateurId,
            String propositionId,
            TypeReaction type
    ) {
        verifierIdentifiant(utilisateurId);
        verifierIdentifiant(propositionId);

        if (type == null) {
            throw new IllegalArgumentException(
                    "Le type de réaction est obligatoire."
            );
        }

        return transactions.executerPourUtilisateur(
                utilisateurId,
                () -> enregistrerDansTransaction(
                        utilisateurId,
                        propositionId,
                        type
                )
        );
    }

    private Reaction enregistrerDansTransaction(
            String utilisateurId,
            String propositionId,
            TypeReaction type
    ) {
        if (!utilisateurs.existe(utilisateurId)) {
            throw new RessourceIntrouvableException(
                    "Utilisateur",
                    utilisateurId
            );
        }

        Proposition proposition = propositions
                .trouverParId(propositionId)
                .filter(p -> p.utilisateurId().equals(utilisateurId))
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Proposition",
                        propositionId
                ));

        Optional<Reaction> existante =
                reactions.trouverParPropositionId(propositionId);

        if (existante.isPresent()) {
            return traiterRepetition(
                    existante.get(),
                    utilisateurId,
                    propositionId,
                    type
            );
        }

        VecteurCaracteristiques vecteur =
                proposition.caracteristiques();

        if (!parametres.versionCaracteristiques()
                .equals(vecteur.versionDictionnaire())) {
            throw new IllegalArgumentException(
                    "La proposition utilise une version "
                            + "de caractéristiques incompatible."
            );
        }

        EtatLinUcb etat = etats.trouverParUtilisateurId(utilisateurId)
                .orElseGet(() -> new EtatLinUcb(
                        parametres.versionCaracteristiques(),
                        vecteur.dimension(),
                        parametres.lambda()
                ));

        // F4 : le catalogue a pu grandir entre l'enregistrement de l'état et la présentation,
        // ou entre la présentation et la réaction. Les deux passent à la plus grande dimension.
        int dimension = Math.max(etat.dimension(), vecteur.dimension());

        // Réutilise le vecteur enregistré lors de la présentation.
        EtatLinUcb nouvelEtat = etat
                .agrandir(dimension, parametres.lambda())
                .apresReaction(vecteur.agrandir(dimension), type);

        Reaction reaction = new Reaction(
                utilisateurId,
                propositionId,
                type,
                horloge.instant()
        );

        reactions.enregistrer(reaction);
        etats.enregistrer(utilisateurId, nouvelEtat);

        return reaction;
    }

    private static Reaction traiterRepetition(
            Reaction existante,
            String utilisateurId,
            String propositionId,
            TypeReaction type
    ) {
        if (!existante.utilisateurId().equals(utilisateurId)
                || !existante.propositionId().equals(propositionId)) {
            throw new IllegalStateException(
                    "La réaction chargée ne correspond pas à la proposition."
            );
        }

        if (existante.type() != type) {
            throw new ReactionDejaEnregistreeException(propositionId);
        }

        // Conserve la première date et évite un nouvel apprentissage.
        return existante;
    }

    private static void verifierIdentifiant(String identifiant) {
        if (identifiant == null || identifiant.isBlank()) {
            throw new IllegalArgumentException(
                    "Un identifiant non vide est obligatoire."
            );
        }
    }
}