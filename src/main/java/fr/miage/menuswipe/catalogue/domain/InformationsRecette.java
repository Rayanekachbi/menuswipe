package fr.miage.menuswipe.catalogue.domain;

import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * Informations complémentaires d'une recette, affichées sur sa carte (F4).
 *
 * @param photo adresse de la photo du plat sur le site d'origine ; absente pour une recette sans photo
 */
public record InformationsRecette(long recetteId, Etiquettes etiquettes, OptionalInt dureePreparationMinutes,
                                  Optional<String> photo) {

    public InformationsRecette {
        Objects.requireNonNull(etiquettes, "Les étiquettes sont obligatoires, même inconnues.");
        Objects.requireNonNull(dureePreparationMinutes, "La durée doit être renseignée, même vide.");
        Objects.requireNonNull(photo, "La photo doit être renseignée, même vide.");
    }
}
