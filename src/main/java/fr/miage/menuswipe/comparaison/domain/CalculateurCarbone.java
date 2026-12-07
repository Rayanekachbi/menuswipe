package fr.miage.menuswipe.comparaison.domain;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Estimation des impacts des ingrédients, en kg CO2e par portion. */
public final class CalculateurCarbone {

    /**
     * La quantité utilise l'unité du catalogue (G, ML ou PIECE).
     * grammesParUnite vaut 1 pour G ; pour ML et PIECE, une conversion
     * documentée doit être fournie. Une donnée absente reste Optional.empty().
     */
    public record Ligne(
            int quantite,
            Optional<BigDecimal> grammesParUnite,
            Optional<BigDecimal> facteurKgCo2eParKg) {

        public Ligne {
            if (quantite <= 0) {
                throw new IllegalArgumentException("La quantité doit être strictement positive");
            }
            Objects.requireNonNull(grammesParUnite, "grammesParUnite");
            Objects.requireNonNull(facteurKgCo2eParKg, "facteurKgCo2eParKg");
            if (grammesParUnite.filter(masse -> masse.signum() <= 0).isPresent()) {
                throw new IllegalArgumentException("La masse par unité doit être strictement positive");
            }
            if (facteurKgCo2eParKg.filter(facteur -> facteur.signum() < 0).isPresent()) {
                throw new IllegalArgumentException("Le facteur carbone ne peut pas être négatif");
            }
        }
    }

    /**
     * Aucun résultat partiel : si une ligne est incomplète, l'estimation
     * de la recette entière est indisponible. Une recette vide l'est aussi.
     * La précision DECIMAL128 gère les divisions non terminées, par exemple
     * par 3. L'arrondi destiné à l'écran sera effectué séparément.
     */
    public Optional<BigDecimal> estimerParPortion(List<Ligne> lignes, int portions) {
        if (portions <= 0) {
            throw new IllegalArgumentException("Le nombre de portions doit être strictement positif");
        }
        List<Ligne> ingredients = List.copyOf(lignes);
        if (ingredients.isEmpty()) {
            return Optional.empty();
        }

        BigDecimal total = BigDecimal.ZERO;
        for (Ligne ligne : ingredients) {
            if (ligne.grammesParUnite().isEmpty() || ligne.facteurKgCo2eParKg().isEmpty()) {
                return Optional.empty();
            }
            BigDecimal masseKg = BigDecimal.valueOf(ligne.quantite())
                    .multiply(ligne.grammesParUnite().orElseThrow())
                    .movePointLeft(3);
            total = total.add(masseKg.multiply(ligne.facteurKgCo2eParKg().orElseThrow()));
        }

        return Optional.of(total.divide(BigDecimal.valueOf(portions), MathContext.DECIMAL128));
    }
}