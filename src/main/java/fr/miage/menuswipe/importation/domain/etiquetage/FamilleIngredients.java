package fr.miage.menuswipe.importation.domain.etiquetage;

import java.util.regex.Pattern;

/**
 * Famille d'ingrédients reconnue par mots-clés dans un nom simplifié (minuscules, sans accents ni ponctuation).
 *
 * <p>Un mot-clé est reconnu au singulier ou au pluriel (s ou x), jamais au milieu d'un mot : « lard » ne reconnaît
 * pas « lardons ». Un mot d'exclusion l'emporte : « bouillon de bœuf » n'est pas de la viande. Chaque liste est
 * compilée une fois en une seule expression régulière.
 */
record FamilleIngredients(Pattern motsCles, Pattern exclusions) {

    /** Expression qui ne reconnaît jamais rien : une famille sans exclusion. */
    static final String SANS_EXCLUSION = "(?!)";

    static FamilleIngredients de(String exclusions, String... motsCles) {
        return new FamilleIngredients(
                Pattern.compile("\\b(?:" + String.join("|", motsCles) + ")[sx]?\\b"),
                Pattern.compile("\\b(?:" + exclusions + ")\\b"));
    }

    boolean reconnait(String nomSimplifie) {
        return motsCles.matcher(nomSimplifie).find() && !exclusions.matcher(nomSimplifie).find();
    }
}
