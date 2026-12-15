package fr.miage.menuswipe.comparaison.domain;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Sélectionne des alternatives à partir de recettes déjà évaluées. */
public final class SelectionneurAlternatives {

    public enum Priorite {
        CARBONE, SAISON
    }

    public record Recette(
            long id,
            String nom,
            Optional<BigDecimal> carboneParPortion,
            CalculateurSaison.Resultat saison) {

        public Recette {
            if (id <= 0) {
                throw new IllegalArgumentException("L'identifiant de recette doit être positif");
            }
            Objects.requireNonNull(nom, "nom");
            if (nom.isBlank()) {
                throw new IllegalArgumentException("Le nom de recette ne peut pas être vide");
            }
            Objects.requireNonNull(carboneParPortion, "carboneParPortion");
            Objects.requireNonNull(saison, "saison");
            if (carboneParPortion.filter(valeur -> valeur.signum() < 0).isPresent()) {
                throw new IllegalArgumentException("L'empreinte carbone ne peut pas être négative");
            }
        }
    }

    /**
     * critereDisponible = false : le critère choisi manque pour la référence.
     * true avec une liste vide : comparaison possible, mais aucune amélioration.
     */
    public record Comparaison(
            Recette reference,
            Priorite priorite,
            boolean critereDisponible,
            List<Recette> alternatives) {

        public Comparaison {
            Objects.requireNonNull(reference, "reference");
            Objects.requireNonNull(priorite, "priorite");
            alternatives = List.copyOf(alternatives);
            if (!critereDisponible && !alternatives.isEmpty()) {
                throw new IllegalArgumentException("Un critère indisponible ne permet pas de proposer des alternatives");
            }
        }
    }

    /**
     * L'appelant doit fournir exclusivement les recettes aimées de l'utilisateur.
     * La référence doit appartenir à cette liste. Ce composant ne lit aucune base.
     */
    public Comparaison comparer(long referenceId, List<Recette> recettesAimees, Priorite priorite) {
        Objects.requireNonNull(priorite, "priorite");
        Map<Long, Recette> parId = new HashMap<>();
        for (Recette recette : List.copyOf(recettesAimees)) {
            if (parId.putIfAbsent(recette.id(), recette) != null) {
                throw new IllegalArgumentException("Une recette apparaît plusieurs fois dans la liste");
            }
        }

        Recette reference = parId.get(referenceId);
        if (reference == null) {
            throw new IllegalArgumentException("La recette de référence ne fait pas partie des recettes aimées fournies");
        }
        if (!estDisponible(reference, priorite)) {
            return new Comparaison(reference, priorite, false, List.of());
        }

        Comparator<Recette> ordre = ordreDuCritere(priorite);
        List<Recette> alternatives = parId.values().stream()
                .filter(recette -> recette.id() != referenceId)
                .filter(recette -> estDisponible(recette, priorite))
                .filter(recette -> ordre.compare(recette, reference) < 0)
                .sorted(ordre.thenComparingLong(Recette::id))
                .toList();

        return new Comparaison(reference, priorite, true, alternatives);
    }

    private boolean estDisponible(Recette recette, Priorite priorite) {
        return switch (priorite) {
            case CARBONE -> recette.carboneParPortion().isPresent();
            case SAISON -> recette.saison().statut() == CalculateurSaison.StatutResultat.DISPONIBLE;
        };
    }

    private Comparator<Recette> ordreDuCritere(Priorite priorite) {
        return switch (priorite) {
            case CARBONE -> Comparator.comparing(recette -> recette.carboneParPortion().orElseThrow());
            case SAISON -> (gauche, droite) -> comparerSaisonDecroissante(gauche.saison(), droite.saison());
        };
    }

    /** Compare a/b et c/d par a*d et c*b, sans arrondir les pourcentages. */
    private int comparerSaisonDecroissante(CalculateurSaison.Resultat gauche, CalculateurSaison.Resultat droite) {
        long produitGauche = (long) gauche.deSaison() * droite.concernes();
        long produitDroite = (long) droite.deSaison() * gauche.concernes();
        return Long.compare(produitDroite, produitGauche);
    }
}