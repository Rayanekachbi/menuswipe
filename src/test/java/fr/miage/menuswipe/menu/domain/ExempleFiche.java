package fr.miage.menuswipe.menu.domain;

import static fr.miage.menuswipe.menu.domain.RecetteBuilder.ingredient;
import static fr.miage.menuswipe.menu.domain.RecetteBuilder.ingredientSansPaquet;
import static fr.miage.menuswipe.menu.domain.RecetteBuilder.recette;

import fr.miage.menuswipe.catalogue.domain.Ingredient;

/** Exemple de la fiche F2 (section « Exemple ») : k = 2, nombre de personnes égal aux portions (4). */
public final class ExempleFiche {

    public static final int PORTIONS = 4;
    public static final double PENALITE = 0.35;

    public static final Ingredient PATES = ingredient(1, "Pâtes", 500);
    public static final Ingredient CREME = ingredient(2, "Crème fraîche", 200);
    public static final Ingredient LARDONS = ingredient(3, "Lardons", 200);
    public static final Ingredient FROMAGE = ingredient(4, "Fromage râpé", 200);
    public static final Ingredient POIS_CHICHES = ingredient(5, "Pois chiches", 400);
    public static final Ingredient LAIT_DE_COCO = ingredient(6, "Lait de coco", 400);
    public static final Ingredient RIZ = ingredient(7, "Riz", 1000);
    public static final Ingredient OIGNON = ingredientSansPaquet(8, "Oignon");
    public static final Ingredient TOMATE = ingredientSansPaquet(9, "Tomate");

    public static final RecetteCandidate CARBONARA = recette(1, "Pâtes carbonara").portions(PORTIONS)
            .avec(PATES, 400).avec(CREME, 200).avec(LARDONS, 200)
            .notee(0.80);

    public static final RecetteCandidate CURRY = recette(2, "Curry de pois chiches").portions(PORTIONS)
            .avec(POIS_CHICHES, 400).avec(LAIT_DE_COCO, 400).avec(RIZ, 300).avec(OIGNON, 1).avec(TOMATE, 2)
            .notee(0.75);

    public static final RecetteCandidate GRATIN = recette(3, "Gratin de pâtes").portions(PORTIONS)
            .avec(PATES, 400).avec(CREME, 200).avec(FROMAGE, 150)
            .notee(0.70);

    private ExempleFiche() {
    }
}
