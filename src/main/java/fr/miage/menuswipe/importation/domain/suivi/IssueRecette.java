package fr.miage.menuswipe.importation.domain.suivi;

/** Ce qu'il est advenu d'une URL de recette pendant un import. */
public enum IssueRecette {
    IMPORTEE,
    /** Même URL, ou même nom normalisé et mêmes ingrédients qu'une recette existante. */
    DOUBLON,
    /** Page sans recette exploitable : pas de JSON-LD Recipe, pas de portions, pas d'ingrédient lisible. */
    REJETEE,
    /** Problème technique : page illisible, ou enregistrement refusé. */
    ERREUR
}
