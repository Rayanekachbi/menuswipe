package fr.miage.menuswipe.menu.domain;

import fr.miage.menuswipe.catalogue.domain.Ingredient;
import fr.miage.menuswipe.catalogue.domain.LigneRecette;
import fr.miage.menuswipe.catalogue.domain.Recette;
import java.text.Collator;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/** Liste de courses d'un menu : une ligne par ingrédient, triée par nom. */
public record ListeCourses(int nombrePersonnes, List<LigneCourses> lignes) {

    public ListeCourses {
        LimitesMenu.verifierNombrePersonnes(nombrePersonnes);
        lignes = List.copyOf(Objects.requireNonNull(lignes, "Les lignes sont obligatoires."));
    }

    /**
     * Met les recettes à l'échelle de {@code nombrePersonnes}, additionne les quantités exactes de tous les repas,
     * puis arrondit une seule fois à l'entier supérieur : q = ⌈ Σ quantité × p / portions ⌉.
     *
     * <p>Pour rester exact, chaque quantité est comptée en fractions 1/D, avec D le PPCM des portions des recettes
     * du menu : quantité × p / portions = quantité × p × (D / portions) / D, où D / portions est entier.
     */
    public static ListeCourses pour(List<Recette> repas, int nombrePersonnes) {
        long denominateur = repas.stream().mapToLong(Recette::portions).reduce(1, Arithmetique::ppcm);

        Map<Long, Ingredient> ingredients = new LinkedHashMap<>();
        Map<Long, Long> numerateurs = new LinkedHashMap<>();
        for (Recette recette : repas) {
            long facteur = Math.multiplyExact(nombrePersonnes, denominateur / recette.portions());
            for (LigneRecette ligne : recette.lignes()) {
                long id = ligne.ingredient().id();
                ingredients.putIfAbsent(id, ligne.ingredient());
                numerateurs.merge(id, Math.multiplyExact(ligne.quantite(), facteur), Math::addExact);
            }
        }

        // ordre alphabétique français : « Épinards » et « Œuf » se rangent avec le E et le O, pas après le Z
        Collator ordreAlphabetique = Collator.getInstance(Locale.FRENCH);
        List<LigneCourses> lignes = ingredients.values().stream()
                .map(ingredient -> new LigneCourses(ingredient,
                        Math.ceilDiv(numerateurs.get(ingredient.id()), denominateur)))
                .sorted(Comparator.comparing((LigneCourses ligne) -> ligne.ingredient().nom(), ordreAlphabetique))
                .toList();
        return new ListeCourses(nombrePersonnes, lignes);
    }

    /** Restes du menu : somme des fractions de paquet non utilisées. */
    public double restes() {
        return lignes.stream().mapToDouble(LigneCourses::fractionRestante).sum();
    }
}
