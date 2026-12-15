package fr.miage.menuswipe.importation.domain;

import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * Recette lue sur une page, exploitable : elle a un nom, des portions et au moins une ligne d'ingrédient.
 *
 * @param photo adresse http(s) absolue de la photo du plat, sur le site d'origine
 */
public record RecetteExtraite(String nom, String url, int portions, List<String> lignes, OptionalInt dureeMinutes,
                             Optional<String> photo) {

    public RecetteExtraite {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de la recette est obligatoire.");
        }
        verifierUrl(url, "L'URL de la recette");
        if (portions < 1) {
            throw new IllegalArgumentException("Une recette compte au moins une portion.");
        }
        lignes = List.copyOf(Objects.requireNonNull(lignes));
        if (lignes.isEmpty()) {
            throw new IllegalArgumentException("Une recette contient au moins une ligne d'ingrédient.");
        }
        Objects.requireNonNull(dureeMinutes);
        if (dureeMinutes.isPresent() && dureeMinutes.getAsInt() <= 0) {
            throw new IllegalArgumentException("La durée de préparation doit être strictement positive.");
        }
        Objects.requireNonNull(photo, "La photo doit être renseignée, même vide.");
        photo.ifPresent(adresse -> verifierUrl(adresse, "L'URL de la photo"));
    }

    private static void verifierUrl(String url, String champ) {
        Objects.requireNonNull(url, champ + " est obligatoire.");
        URI adresse = URI.create(url);
        String schema = adresse.getScheme() == null ? "" : adresse.getScheme().toLowerCase(Locale.ROOT);
        if (!(schema.equals("http") || schema.equals("https")) || adresse.getHost() == null) {
            throw new IllegalArgumentException(champ + " doit être une adresse http(s) absolue.");
        }
    }
}
