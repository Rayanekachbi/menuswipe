package fr.miage.menuswipe.importation.adapter.out.site;

import fr.miage.menuswipe.importation.application.port.out.ExtracteurRecette;
import fr.miage.menuswipe.importation.domain.DonneesRecette;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import tools.jackson.core.JacksonException;
import tools.jackson.core.json.JsonReadFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Extraction de la recette décrite en JSON-LD (schema.org/Recipe) dans une page.
 *
 * <p>Les sites publient ce bloc pour les moteurs de recherche : il est bien plus stable que la mise en page.
 * La recette peut être à la racine, dans un tableau, dans un {@code @graph} ou dans un {@code mainEntity}.
 */
public final class ExtracteurJsonLd implements ExtracteurRecette {

    private static final Pattern BALISE_SCRIPT = Pattern.compile("<script\\b([^>]*)>", Pattern.CASE_INSENSITIVE);
    private static final Pattern FIN_SCRIPT = Pattern.compile("</script", Pattern.CASE_INSENSITIVE);
    private static final String TYPE_JSON_LD = "application/ld+json";
    private static final Pattern CHIFFRE = Pattern.compile("\\d");
    /** Assez pour @graph → WebPage → mainEntity → Recipe ; borne la récursion sur un document piégé. */
    private static final int PROFONDEUR_MAX = 8;

    // des sites laissent des retours à la ligne bruts ou une virgule finale : on les tolère
    private final JsonMapper json = JsonMapper.builder()
            .enable(JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS, JsonReadFeature.ALLOW_TRAILING_COMMA)
            .build();

    @Override
    public Optional<DonneesRecette> extraire(String page) {
        for (String bloc : blocsJsonLd(page)) {
            Optional<JsonNode> recette = lire(bloc).flatMap(racine -> chercherRecette(racine, 0));
            if (recette.isPresent()) {
                return Optional.of(versDonnees(recette.get()));
            }
        }
        return Optional.empty();
    }

    private static List<String> blocsJsonLd(String page) {
        List<String> blocs = new ArrayList<>();
        Matcher balise = BALISE_SCRIPT.matcher(page);
        Matcher fin = FIN_SCRIPT.matcher(page);
        int position = 0;
        while (balise.find(position) && fin.find(balise.end())) {
            if (balise.group(1).toLowerCase(Locale.ROOT).contains(TYPE_JSON_LD)) {
                blocs.add(page.substring(balise.end(), fin.start()));
            }
            position = fin.end();
        }
        return blocs;
    }

    /** Un bloc mal formé n'empêche pas de lire les suivants. */
    private Optional<JsonNode> lire(String bloc) {
        String contenu = bloc.strip();
        if (contenu.startsWith("<!--") && contenu.endsWith("-->")) {
            contenu = contenu.substring(4, contenu.length() - 3).strip();
        }
        if (contenu.isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.of(json.readTree(contenu));
        } catch (JacksonException e) {
            return Optional.empty();
        }
    }

    private static Optional<JsonNode> chercherRecette(JsonNode noeud, int profondeur) {
        if (profondeur > PROFONDEUR_MAX || !(noeud.isObject() || noeud.isArray())) {
            return Optional.empty();
        }
        if (noeud.isObject() && estUneRecette(noeud.get("@type"))) {
            return Optional.of(noeud);
        }
        for (JsonNode enfant : noeud.values()) {
            Optional<JsonNode> recette = chercherRecette(enfant, profondeur + 1);
            if (recette.isPresent()) {
                return recette;
            }
        }
        return Optional.empty();
    }

    /** « Recipe », « schema:Recipe », « https://schema.org/Recipe », seul ou dans un tableau de types. */
    private static boolean estUneRecette(JsonNode type) {
        if (type == null) {
            return false;
        }
        if (type.isArray()) {
            return type.values().stream().anyMatch(ExtracteurJsonLd::estUneRecette);
        }
        if (!type.isString()) {
            return false;
        }
        String valeur = type.stringValue();
        return "Recipe".equals(valeur) || valeur.endsWith("/Recipe") || valeur.endsWith(":Recipe");
    }

    private static DonneesRecette versDonnees(JsonNode recette) {
        return new DonneesRecette(
                texte(recette.get("name")).or(() -> texte(recette.get("headline"))),
                rendement(recette.get("recipeYield")),
                ingredients(recette.has("recipeIngredient") ? recette.get("recipeIngredient") : recette.get("ingredients")),
                texte(recette.get("totalTime")),
                texte(recette.get("prepTime")),
                texte(recette.get("cookTime")),
                image(recette.get("image")));
    }

    /** « image » : une adresse, un ImageObject (url ou contentUrl), ou un tableau des deux : la première. */
    private static Optional<String> image(JsonNode noeud) {
        if (noeud == null) {
            return Optional.empty();
        }
        if (noeud.isArray()) {
            return noeud.values().stream().map(ExtracteurJsonLd::image).flatMap(Optional::stream).findFirst();
        }
        if (noeud.isObject()) {
            return image(noeud.has("url") ? noeud.get("url") : noeud.get("contentUrl"));
        }
        return noeud.isString() && !noeud.stringValue().isBlank()
                ? Optional.of(noeud.stringValue().strip())
                : Optional.empty();
    }

    /** Texte d'une valeur simple, ou d'une valeur structurée (QuantitativeValue, PropertyValue…). */
    private static Optional<String> texte(JsonNode noeud) {
        if (noeud == null) {
            return Optional.empty();
        }
        if (noeud.isString() || noeud.isNumber()) {
            String texte = TexteHtml.enTexte(noeud.asString());
            return texte.isEmpty() ? Optional.empty() : Optional.of(texte);
        }
        if (noeud.isObject()) {
            for (String cle : List.of("value", "name", "text", "@value")) {
                Optional<String> texte = texte(noeud.get(cle));
                if (texte.isPresent()) {
                    return texte;
                }
            }
        }
        return Optional.empty();
    }

    /** Un tableau mêle souvent « 4 » et « 4 personnes » : on préfère la première valeur chiffrée. */
    private static Optional<String> rendement(JsonNode noeud) {
        if (noeud == null || !noeud.isArray()) {
            return texte(noeud);
        }
        List<String> valeurs = noeud.values().stream().map(ExtracteurJsonLd::texte).flatMap(Optional::stream).toList();
        return valeurs.stream().filter(valeur -> CHIFFRE.matcher(valeur).find()).findFirst()
                .or(() -> valeurs.stream().findFirst());
    }

    private static List<String> ingredients(JsonNode noeud) {
        if (noeud == null) {
            return List.of();
        }
        if (noeud.isArray()) {
            return noeud.values().stream().map(ExtracteurJsonLd::texte).flatMap(Optional::stream).toList();
        }
        return texte(noeud).map(List::of).orElse(List.of());
    }
}
