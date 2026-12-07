package fr.miage.menuswipe.comparaison.application.port.out;

import fr.miage.menuswipe.comparaison.domain.CalculateurSaison;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/** Lecture groupée des références, indexées par identifiant d'ingrédient. */
public interface LireReferencesEnvironnementales {

    Map<Long, Reference> lire(Set<Long> ingredientIds);

    /** Les sources décrivent les correspondances et conversions retenues. */
    record Reference(
            Optional<BigDecimal> facteurKgCo2eParKg,
            Optional<BigDecimal> grammesParMl,
            Optional<BigDecimal> grammesParPiece,
            CalculateurSaison.Ingredient saison,
            String sourceCarbone,
            String sourceConversion,
            String sourceSaison) {

        public Reference {
            Objects.requireNonNull(facteurKgCo2eParKg);
            Objects.requireNonNull(grammesParMl);
            Objects.requireNonNull(grammesParPiece);
            Objects.requireNonNull(saison);
            Objects.requireNonNull(sourceCarbone);
            Objects.requireNonNull(sourceConversion);
            Objects.requireNonNull(sourceSaison);

            if (facteurKgCo2eParKg.filter(v -> v.signum() < 0).isPresent()) {
                throw new IllegalArgumentException("Facteur carbone négatif");
            }

            if (grammesParMl.filter(v -> v.signum() <= 0).isPresent()
                    || grammesParPiece.filter(v -> v.signum() <= 0).isPresent()) {
                throw new IllegalArgumentException(
                        "Une conversion doit être strictement positive");
            }

            if (facteurKgCo2eParKg.isPresent() && sourceCarbone.isBlank()) {
                throw new IllegalArgumentException(
                        "La source du facteur carbone est obligatoire");
            }

            if ((grammesParMl.isPresent() || grammesParPiece.isPresent())
                    && sourceConversion.isBlank()) {
                throw new IllegalArgumentException(
                        "La source de la conversion est obligatoire");
            }

            if (saison.statut() == CalculateurSaison.StatutIngredient.DOCUMENTE
                    && sourceSaison.isBlank()) {
                throw new IllegalArgumentException(
                        "La source du calendrier est obligatoire");
            }
        }
    }
}