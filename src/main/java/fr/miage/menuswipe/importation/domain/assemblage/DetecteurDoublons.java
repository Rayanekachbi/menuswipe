package fr.miage.menuswipe.importation.domain.assemblage;

import fr.miage.menuswipe.catalogue.domain.CompositionRecette;
import fr.miage.menuswipe.importation.domain.analyse.Normaliseur;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * Doublon de contenu (F4, étape 6) : même nom normalisé et même ensemble d'ingrédients qu'une recette active.
 * Test en O(1) attendu, par une table de hachage des signatures.
 */
public final class DetecteurDoublons {

    private final Set<Signature> connues = new HashSet<>();

    private record Signature(String nom, Set<Long> ingredients) {
    }

    public DetecteurDoublons(Collection<CompositionRecette> recettes) {
        recettes.forEach(recette -> ajouter(recette.nom(), recette.ingredientIds()));
    }

    public boolean estDoublon(String nomRecette, Set<Long> ingredients) {
        return connues.contains(signature(nomRecette, ingredients));
    }

    /** Une recette importée devient une référence pour les recettes suivantes du même import. */
    public void ajouter(String nomRecette, Set<Long> ingredients) {
        connues.add(signature(nomRecette, ingredients));
    }

    private static Signature signature(String nomRecette, Set<Long> ingredients) {
        return new Signature(Normaliseur.normaliser(nomRecette), Set.copyOf(ingredients));
    }
}
