package fr.miage.menuswipe.menu.domain;

import static fr.miage.menuswipe.menu.domain.RecetteBuilder.ingredient;
import static fr.miage.menuswipe.menu.domain.RecetteBuilder.ingredientSansPaquet;
import static fr.miage.menuswipe.menu.domain.RecetteBuilder.recette;

import fr.miage.menuswipe.catalogue.domain.Ingredient;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Problèmes de composition aléatoires mais reproductibles (graine fixe), proches du jeu de démonstration :
 * une dizaine d'ingrédients partagés entre les recettes, des formats de vente variés, de 1 à 6 portions.
 */
final class GenerateurDeProblemes {

    private static final int NOMBRE_INGREDIENTS = 10;
    private static final int INGREDIENTS_PAR_RECETTE_MAX = 4;
    private static final long PREMIER_ID_AVENTURE = 1_000;
    private static final double PENALITE = 0.35;
    private static final int PETIT_NOMBRE_REPAS_MAX = 8;
    private static final int PETIT_SURPLUS_CANDIDATES = 4;

    private final Random alea;
    private final List<Ingredient> ingredients = new ArrayList<>();

    GenerateurDeProblemes(Random alea) {
        this.alea = alea;
        for (int i = 1; i <= NOMBRE_INGREDIENTS; i++) {
            // un ingrédient sur quatre s'achète à l'unité, sans format de vente
            ingredients.add(alea.nextInt(4) == 0
                    ? ingredientSansPaquet(i, "Ingrédient " + i)
                    : ingredient(i, "Ingrédient " + i, 100 + alea.nextInt(900)));
        }
    }

    /** Jusqu'à 8 repas et une dizaine de candidates : quelques milliers de menus, à la portée de l'exhaustif. */
    ProblemeComposition petitProblemeAuHasard() {
        return problemeAuHasard(PETIT_NOMBRE_REPAS_MAX, PETIT_SURPLUS_CANDIDATES);
    }

    /** Jusqu'à 14 repas et 20 candidates : la taille réelle d'une génération. */
    ProblemeComposition grandProblemeAuHasard() {
        return problemeAuHasard(LimitesMenu.NOMBRE_REPAS_MAX, LimitesMenu.TAILLE_MAX_ECHANTILLON);
    }

    private ProblemeComposition problemeAuHasard(int nombreRepasMax, int surplusCandidatesMax) {
        int nombreRepas = 1 + alea.nextInt(nombreRepasMax);
        int nombreAventure = alea.nextInt(Math.min(LimitesMenu.NOMBRE_REPAS_AVENTURE_MAX, nombreRepas) + 1);
        int placesLibres = nombreRepas - nombreAventure;
        int nombreCandidates = Math.max(placesLibres, 1) + alea.nextInt(surplusCandidatesMax + 1);
        return probleme(Math.min(nombreCandidates, LimitesMenu.TAILLE_MAX_ECHANTILLON), nombreRepas, nombreAventure);
    }

    ProblemeComposition probleme(int nombreCandidates, int nombreRepas, int nombreAventure) {
        List<RecetteCandidate> candidates = new ArrayList<>();
        for (int i = 1; i <= nombreCandidates; i++) {
            candidates.add(recetteAuHasard(i));
        }
        List<RecetteCandidate> aventure = new ArrayList<>();
        for (int i = 0; i < nombreAventure; i++) {
            aventure.add(recetteAuHasard(PREMIER_ID_AVENTURE + i));
        }
        return new ProblemeComposition(candidates, aventure, nombreRepas, 1 + alea.nextInt(6), PENALITE);
    }

    private RecetteCandidate recetteAuHasard(long id) {
        RecetteBuilder recette = recette(id, "Recette " + id).portions(1 + alea.nextInt(6));
        List<Ingredient> melange = new ArrayList<>(ingredients);
        Collections.shuffle(melange, alea);
        int nombreIngredients = 1 + alea.nextInt(INGREDIENTS_PAR_RECETTE_MAX);
        for (Ingredient ingredient : melange.subList(0, nombreIngredients)) {
            recette.avec(ingredient, 1 + alea.nextInt(500));
        }
        return recette.notee(alea.nextDouble());
    }
}
