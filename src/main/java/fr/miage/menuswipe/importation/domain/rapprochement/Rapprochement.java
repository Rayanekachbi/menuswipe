package fr.miage.menuswipe.importation.domain.rapprochement;

import fr.miage.menuswipe.catalogue.domain.Ingredient;
import java.util.Objects;
import java.util.Optional;

/**
 * Résultat du rapprochement d'un nom avec le catalogue.
 *
 * @param ingredient  ingrédient retenu ; absent pour {@code NOUVEAU}
 * @param similarite  meilleure similarité trouvée, dans [0 ; 1] ; 1 si et seulement si {@code EXACT}
 * @param concurrent  second candidat, presque à égalité ; présent seulement pour {@code A_VERIFIER}
 */
public record Rapprochement(StatutRapprochement statut, Optional<Ingredient> ingredient, double similarite,
                            Optional<Ingredient> concurrent) {

    public Rapprochement {
        Objects.requireNonNull(statut);
        Objects.requireNonNull(ingredient);
        Objects.requireNonNull(concurrent);
        if (!(similarite >= 0 && similarite <= 1)) {
            throw new IllegalArgumentException("La similarité doit être comprise entre 0 et 1.");
        }
        if ((statut == StatutRapprochement.EXACT) != (similarite == 1.0)) {
            throw new IllegalArgumentException("Un rapprochement est exact si et seulement si sa similarité vaut 1.");
        }
        if ((statut == StatutRapprochement.NOUVEAU) == ingredient.isPresent()) {
            throw new IllegalArgumentException("Seul un ingrédient nouveau n'a pas d'ingrédient retenu.");
        }
        if ((statut == StatutRapprochement.A_VERIFIER) != concurrent.isPresent()) {
            throw new IllegalArgumentException("Seul un rapprochement à vérifier a un concurrent.");
        }
    }

    static Rapprochement exact(Ingredient ingredient) {
        return new Rapprochement(StatutRapprochement.EXACT, Optional.of(ingredient), 1.0, Optional.empty());
    }

    static Rapprochement approche(Ingredient ingredient, double similarite) {
        return new Rapprochement(StatutRapprochement.APPROCHE, Optional.of(ingredient), similarite, Optional.empty());
    }

    static Rapprochement aVerifier(Ingredient ingredient, double similarite, Ingredient concurrent) {
        return new Rapprochement(StatutRapprochement.A_VERIFIER, Optional.of(ingredient), similarite,
                Optional.of(concurrent));
    }

    static Rapprochement nouveau(double meilleureSimilarite) {
        return new Rapprochement(StatutRapprochement.NOUVEAU, Optional.empty(), meilleureSimilarite, Optional.empty());
    }
}
