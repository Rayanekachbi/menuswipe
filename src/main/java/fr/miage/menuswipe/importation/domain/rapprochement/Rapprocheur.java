package fr.miage.menuswipe.importation.domain.rapprochement;

import fr.miage.menuswipe.catalogue.domain.Ingredient;
import fr.miage.menuswipe.importation.domain.analyse.Normaliseur;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Rapproche le nom normalisé d'une ligne des ingrédients du catalogue (F4, étape 5 de l'algorithme).
 *
 * <p>Les noms du catalogue sont normalisés une seule fois et rangés dans une table de hachage :
 * le cas exact coûte O(1). Sinon, on calcule la similarité de Levenshtein avec chaque ingrédient :
 * O(I × L²) pour I ingrédients de longueur au plus L.
 */
public final class Rapprocheur {

    public static final double SEUIL_SIMILARITE = 0.85;
    public static final double ECART_AMBIGU = 0.05;
    /** Absorbe l'erreur d'arrondi de 1 − d/L : 1 − 3/20 doit valoir 0,85, pas 0,849999… */
    private static final double TOLERANCE = 1e-9;

    private final Map<String, Ingredient> parCle = new HashMap<>();
    private final List<Candidat> candidats = new ArrayList<>();

    private record Candidat(String cle, Ingredient ingredient) {
    }

    public Rapprocheur(Collection<Ingredient> catalogue) {
        // par identifiant croissant : deux ingrédients de même clé, on garde le plus ancien
        catalogue.stream().sorted(Comparator.comparingLong(Ingredient::id)).forEach(this::ajouter);
    }

    /** Ajoute un ingrédient créé pendant l'import, pour que les recettes suivantes le retrouvent. */
    public void ajouter(Ingredient ingredient) {
        String cle = Normaliseur.normaliser(ingredient.nom());
        if (!cle.isEmpty() && parCle.putIfAbsent(cle, ingredient) == null) {
            candidats.add(new Candidat(cle, ingredient));
        }
    }

    public Rapprochement rapprocher(String cle) {
        Ingredient exact = parCle.get(cle);
        if (exact != null) {
            return Rapprochement.exact(exact);
        }

        Candidat meilleur = null;
        Candidat second = null;
        double similariteMeilleur = 0;
        double similariteSecond = 0;
        for (Candidat candidat : candidats) {
            double similarite = Levenshtein.similarite(cle, candidat.cle());
            if (similarite > similariteMeilleur) {
                second = meilleur;
                similariteSecond = similariteMeilleur;
                meilleur = candidat;
                similariteMeilleur = similarite;
            } else if (similarite > similariteSecond) {
                second = candidat;
                similariteSecond = similarite;
            }
        }

        if (meilleur == null || !atteintLeSeuil(similariteMeilleur)) {
            return Rapprochement.nouveau(similariteMeilleur);
        }
        if (second != null && atteintLeSeuil(similariteSecond)
                && similariteMeilleur - similariteSecond < ECART_AMBIGU - TOLERANCE) {
            return Rapprochement.aVerifier(meilleur.ingredient(), similariteMeilleur, second.ingredient());
        }
        return Rapprochement.approche(meilleur.ingredient(), similariteMeilleur);
    }

    private static boolean atteintLeSeuil(double similarite) {
        return similarite >= SEUIL_SIMILARITE - TOLERANCE;
    }
}
