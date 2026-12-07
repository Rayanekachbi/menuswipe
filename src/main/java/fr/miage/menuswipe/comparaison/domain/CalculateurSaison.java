package fr.miage.menuswipe.comparaison.domain;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.Month;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/** Compte les ingrédients distincts concernés, sans pondération par leur poids. */
public final class CalculateurSaison {

    public enum StatutIngredient {
        DOCUMENTE, NON_APPLICABLE, INCONNU
    }

    public enum StatutResultat {
        DISPONIBLE, NON_APPLICABLE, INDISPONIBLE
    }

    /**
     * DOCUMENTE : ingrédient concerné dont le calendrier est connu.
     * NON_APPLICABLE : ingrédient explicitement exclu du calcul, comme le fromage.
     * INCONNU : applicabilité ou calendrier manquant ; bloque l'indicateur.
     */
    public record Ingredient(long id, StatutIngredient statut, Set<Month> moisDeSaison) {
        public Ingredient {
            if (id <= 0) {
                throw new IllegalArgumentException("L'identifiant doit être strictement positif");
            }
            Objects.requireNonNull(statut, "statut");
            moisDeSaison = Set.copyOf(moisDeSaison);
            if (statut != StatutIngredient.DOCUMENTE && !moisDeSaison.isEmpty()) {
                throw new IllegalArgumentException("Seul un calendrier documenté peut contenir des mois");
            }
        }
    }

    /** Les deux nombres permettent aussi de comparer les proportions sans arrondi. */
    public record Resultat(StatutResultat statut, int deSaison, int concernes) {
        public Resultat {
            Objects.requireNonNull(statut, "statut");
            if (deSaison < 0 || concernes < 0 || deSaison > concernes) {
                throw new IllegalArgumentException("Les nombres d'ingrédients sont incohérents");
            }
            if (statut == StatutResultat.DISPONIBLE && concernes == 0) {
                throw new IllegalArgumentException("Une proportion disponible exige un dénominateur positif");
            }
            if (statut != StatutResultat.DISPONIBLE && (deSaison != 0 || concernes != 0)) {
                throw new IllegalArgumentException("Un résultat non calculable ne doit pas exposer de compte partiel");
            }
        }

        public Optional<BigDecimal> pourcentage() {
            if (statut != StatutResultat.DISPONIBLE) {
                return Optional.empty();
            }
            return Optional.of(BigDecimal.valueOf(deSaison).multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(concernes), MathContext.DECIMAL128));
        }
    }

    /** Le mois est fourni par l'appelant : pas de date système cachée dans le calcul. */
    public Resultat evaluer(List<Ingredient> ingredients, Month mois) {
        Objects.requireNonNull(mois, "mois");
        Map<Long, Ingredient> uniques = new HashMap<>();
        for (Ingredient ingredient : List.copyOf(ingredients)) {
            Ingredient precedent = uniques.putIfAbsent(ingredient.id(), ingredient);
            if (precedent != null && !precedent.equals(ingredient)) {
                throw new IllegalArgumentException("Deux références contradictoires pour le même ingrédient");
            }
        }

        int concernes = 0;
        int deSaison = 0;
        for (Ingredient ingredient : uniques.values()) {
            if (ingredient.statut() == StatutIngredient.INCONNU) {
                return new Resultat(StatutResultat.INDISPONIBLE, 0, 0);
            }
            if (ingredient.statut() == StatutIngredient.DOCUMENTE) {
                concernes++;
                if (ingredient.moisDeSaison().contains(mois)) {
                    deSaison++;
                }
            }
        }

        if (concernes == 0) {
            return new Resultat(StatutResultat.NON_APPLICABLE, 0, 0);
        }
        return new Resultat(StatutResultat.DISPONIBLE, deSaison, concernes);
    }
}