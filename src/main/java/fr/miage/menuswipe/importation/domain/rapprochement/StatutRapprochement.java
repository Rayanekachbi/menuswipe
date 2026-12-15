package fr.miage.menuswipe.importation.domain.rapprochement;

public enum StatutRapprochement {
    /** Même clé normalisée qu'un ingrédient du catalogue. */
    EXACT,
    /** Un seul ingrédient du catalogue est assez proche (similarité ≥ 0,85). */
    APPROCHE,
    /** Deux ingrédients sont assez proches et presque à égalité : on garde le meilleur, à vérifier. */
    A_VERIFIER,
    /** Aucun ingrédient assez proche : l'ingrédient est créé. */
    NOUVEAU
}
