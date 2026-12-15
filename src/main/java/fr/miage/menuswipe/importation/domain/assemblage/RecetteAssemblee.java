package fr.miage.menuswipe.importation.domain.assemblage;

import fr.miage.menuswipe.catalogue.domain.Etiquettes;
import fr.miage.menuswipe.catalogue.domain.IngredientDemande;
import fr.miage.menuswipe.catalogue.domain.NouvelleRecette;
import fr.miage.menuswipe.importation.domain.RecetteExtraite;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Recette dont chaque ligne est rapprochée du catalogue.
 *
 * @param aVerifier remarques pour le journal du développeur : rapprochements ambigus,
 *                  conversions d'unités approchées, lignes illisibles
 */
public record RecetteAssemblee(RecetteExtraite recette, List<LigneAssemblee> lignes, List<String> aVerifier) {

    public RecetteAssemblee {
        Objects.requireNonNull(recette);
        lignes = List.copyOf(lignes);
        if (lignes.isEmpty()) {
            throw new IllegalArgumentException("Une recette assemblée contient au moins une ligne.");
        }
        aVerifier = List.copyOf(aVerifier);
    }

    /**
     * Ingrédients de la recette, si tous existent déjà au catalogue. Une recette qui crée un ingrédient
     * ne peut pas être le doublon d'une recette existante : elle est forcément différente.
     */
    public Optional<Set<Long>> ingredientsSiTousExistants() {
        Set<Long> identifiants = new HashSet<>();
        for (LigneAssemblee ligne : lignes) {
            if (!(ligne.ingredient() instanceof IngredientDemande.Existant existant)) {
                return Optional.empty();
            }
            identifiants.add(existant.id());
        }
        return Optional.of(Set.copyOf(identifiants));
    }

    public List<String> nomsIngredients() {
        return lignes.stream().map(LigneAssemblee::nom).toList();
    }

    public NouvelleRecette versNouvelleRecette(String source, Etiquettes etiquettes) {
        return new NouvelleRecette(recette.nom(), recette.portions(), source, recette.url(),
                recette.dureeMinutes(), etiquettes,
                lignes.stream().map(ligne -> new NouvelleRecette.Ligne(ligne.ingredient(), ligne.quantite())).toList(),
                recette.photo());
    }
}
