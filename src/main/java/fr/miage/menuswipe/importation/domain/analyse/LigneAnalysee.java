package fr.miage.menuswipe.importation.domain.analyse;

import fr.miage.menuswipe.catalogue.domain.Unite;
import java.util.Objects;

/**
 * Ligne d'ingrédient décomposée.
 *
 * @param quantite   dans l'unité de la ligne, après conversion kg → g, cl et l → ml ; pas encore arrondie
 * @param nomAffiche nom lisible, sans les qualificatifs : il devient le nom de l'ingrédient s'il faut le créer
 * @param cle        clé normalisée du nom, comparée à celles du catalogue
 */
public record LigneAnalysee(String ligneBrute, double quantite, Unite unite, String nomAffiche, String cle) {

    public LigneAnalysee {
        Objects.requireNonNull(ligneBrute);
        if (!Double.isFinite(quantite) || quantite <= 0) {
            throw new IllegalArgumentException("La quantité d'une ligne doit être strictement positive.");
        }
        Objects.requireNonNull(unite);
        if (nomAffiche == null || nomAffiche.isBlank() || cle == null || cle.isBlank()) {
            throw new IllegalArgumentException("Le nom d'une ligne et sa clé normalisée sont obligatoires.");
        }
    }
}
