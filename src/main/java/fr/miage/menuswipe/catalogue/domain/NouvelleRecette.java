package fr.miage.menuswipe.catalogue.domain;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;

/**
 * Recette à ajouter au catalogue (F4) : ses nouveaux ingrédients sont créés avec elle, dans la même transaction.
 * Les longueurs maximales sont celles des colonnes : une valeur trop longue est refusée ici plutôt que par la base.
 *
 * @param photo adresse de la photo du plat sur le site d'origine ; absente si la page n'en donne pas
 */
public record NouvelleRecette(String nom, int portions, String source, String url,
                              OptionalInt dureePreparationMinutes, Etiquettes etiquettes,
                              List<Ligne> lignes, Optional<String> photo) {

    public static final int LONGUEUR_NOM_MAX = 200;
    public static final int LONGUEUR_SOURCE_MAX = 50;
    public static final int LONGUEUR_URL_MAX = 500;

    /** Quantité d'un ingrédient, pour le nombre de portions de la recette. */
    public record Ligne(IngredientDemande ingredient, int quantite) {

        public Ligne {
            Objects.requireNonNull(ingredient, "L'ingrédient de la ligne est obligatoire.");
            if (quantite <= 0) {
                throw new IllegalArgumentException("La quantité d'un ingrédient doit être strictement positive.");
            }
        }
    }

    public NouvelleRecette {
        nom = texteObligatoire(nom, "Le nom de la recette", LONGUEUR_NOM_MAX);
        if (portions <= 0) {
            throw new IllegalArgumentException("Le nombre de portions doit être strictement positif.");
        }
        source = texteObligatoire(source, "La source de la recette", LONGUEUR_SOURCE_MAX);
        verifierUrl(url, "Le lien de la recette");
        Objects.requireNonNull(dureePreparationMinutes, "La durée doit être renseignée, même vide.");
        if (dureePreparationMinutes.isPresent() && dureePreparationMinutes.getAsInt() <= 0) {
            throw new IllegalArgumentException("La durée de préparation doit être strictement positive.");
        }
        Objects.requireNonNull(etiquettes, "Les étiquettes sont obligatoires, même inconnues.");
        lignes = List.copyOf(Objects.requireNonNull(lignes, "Les lignes de la recette sont obligatoires."));
        if (lignes.isEmpty()) {
            throw new IllegalArgumentException("Une recette contient au moins un ingrédient.");
        }
        verifierIngredientsDistincts(lignes);
        Objects.requireNonNull(photo, "La photo doit être renseignée, même vide.");
        photo.ifPresent(adresse -> verifierUrl(adresse, "La photo de la recette"));
    }

    private static String texteObligatoire(String valeur, String champ, int longueurMax) {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(champ + " est obligatoire.");
        }
        String nettoye = valeur.strip();
        if (nettoye.length() > longueurMax) {
            throw new IllegalArgumentException(champ + " dépasse " + longueurMax + " caractères.");
        }
        return nettoye;
    }

    private static void verifierUrl(String url, String champ) {
        if (url == null || url.length() > LONGUEUR_URL_MAX) {
            throw new IllegalArgumentException(champ + " est obligatoire et fait au plus "
                    + LONGUEUR_URL_MAX + " caractères.");
        }
        try {
            URI adresse = new URI(url);
            String schema = adresse.getScheme() == null ? "" : adresse.getScheme().toLowerCase(Locale.ROOT);
            if (!adresse.isAbsolute() || !(schema.equals("http") || schema.equals("https"))
                    || adresse.getHost() == null) {
                throw new IllegalArgumentException(champ + " doit être une adresse http(s) absolue.");
            }
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException(champ + " est mal formé.", e);
        }
    }

    /** La base refuse deux lignes pour le même ingrédient : les doublons sont fusionnés avant d'arriver ici. */
    private static void verifierIngredientsDistincts(List<Ligne> lignes) {
        Set<Object> vus = new HashSet<>();
        for (Ligne ligne : lignes) {
            Object cle = switch (ligne.ingredient()) {
                case IngredientDemande.Existant existant -> existant.id();
                case IngredientDemande.Nouveau nouveau -> nouveau.nom().toLowerCase(Locale.ROOT);
            };
            if (!vus.add(cle)) {
                throw new IllegalArgumentException("Un ingrédient apparaît deux fois dans la recette.");
            }
        }
    }
}
