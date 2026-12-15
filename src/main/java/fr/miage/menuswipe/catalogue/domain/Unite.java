package fr.miage.menuswipe.catalogue.domain;

/**
 * Unité de base d'un ingrédient : les quantités sont des entiers dans cette unité.
 *
 * <p>Pincée et cuillères (F4) sont gardées telles quelles quand une recette importée les emploie :
 * les convertir en grammes ou en millilitres donnerait une précision qu'elles n'ont pas.
 */
public enum Unite {
    G,
    ML,
    PIECE,
    PINCEE,
    CUILLERE_CAFE,
    CUILLERE_SOUPE
}
