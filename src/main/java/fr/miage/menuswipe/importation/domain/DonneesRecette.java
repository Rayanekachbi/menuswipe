package fr.miage.menuswipe.importation.domain;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Champs du bloc JSON-LD {@code Recipe} d'une page, tels que le site les écrit, sans interprétation.
 * C'est {@link LectureRecette} qui décide si la recette est exploitable.
 *
 * @param image adresse de la première image du plat, telle que le site l'écrit
 */
public record DonneesRecette(Optional<String> nom, Optional<String> rendement, List<String> ingredients,
                             Optional<String> dureeTotale, Optional<String> dureePreparation,
                             Optional<String> dureeCuisson, Optional<String> image) {

    public DonneesRecette {
        Objects.requireNonNull(nom);
        Objects.requireNonNull(rendement);
        ingredients = List.copyOf(Objects.requireNonNull(ingredients));
        Objects.requireNonNull(dureeTotale);
        Objects.requireNonNull(dureePreparation);
        Objects.requireNonNull(dureeCuisson);
        Objects.requireNonNull(image);
    }
}
