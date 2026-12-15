package fr.miage.menuswipe.importation.domain.etiquetage;

/**
 * Ce que les listes fermées reconnaissent dans une recette : de quoi appliquer les règles de prix et de santé.
 *
 * @param viande            viande rouge, porc, charcuterie ou gibier
 * @param poissonOuVolaille poisson, fruits de mer ou volaille
 * @param luxe              un produit cher, dans les ingrédients ou le nom
 * @param ingredientsGras   nombre d'ingrédients gras (beurre, crème, fromages, lardons…)
 * @param platGourmand      nom d'un plat riche ou de restauration rapide
 * @param principaux        nombre d'ingrédients qui ne sont pas des assaisonnements
 * @param variete           nombre d'ingrédients principaux qui ne sont pas gras : ce qui rend un plat varié
 */
record ProfilRecette(boolean viande, boolean poissonOuVolaille, boolean luxe, int ingredientsGras,
                     boolean platGourmand, int principaux, int variete) {

    /** Viande, poisson ou volaille : un plat qui n'est pas végétarien. */
    boolean produitAnimal() {
        return viande || poissonOuVolaille;
    }
}
