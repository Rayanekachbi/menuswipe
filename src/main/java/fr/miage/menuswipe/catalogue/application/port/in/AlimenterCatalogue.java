package fr.miage.menuswipe.catalogue.application.port.in;

import fr.miage.menuswipe.catalogue.domain.CompositionRecette;
import fr.miage.menuswipe.catalogue.domain.Ingredient;
import fr.miage.menuswipe.catalogue.domain.NouvelleRecette;
import fr.miage.menuswipe.catalogue.domain.RecetteAjoutee;
import java.util.List;

/** Ajout et retrait des recettes importées dans le catalogue, utilisé par l'import (F4). */
public interface AlimenterCatalogue {

    /** Tous les ingrédients, par identifiant croissant : l'import y rapproche les lignes des recettes. */
    List<Ingredient> ingredients();

    /** Nom et ingrédients de chaque recette active, pour repérer les doublons de contenu. */
    List<CompositionRecette> compositionsRecettesActives();

    /** Vrai si une recette du catalogue, active ou non, porte déjà ce lien. */
    boolean contientUrl(String url);

    /**
     * Ajoute la recette, ses lignes et ses étiquettes, et crée ses nouveaux ingrédients, dans une seule
     * transaction : en cas d'échec, rien n'est conservé.
     */
    RecetteAjoutee ajouter(NouvelleRecette recette);

    /**
     * Retire toutes les recettes importées (celles qui ont un lien), avec leurs lignes ; les recettes de
     * démonstration et les ingrédients restent. Aucune proposition ni aucun repas ne doit plus les désigner.
     */
    void retirerRecettesImportees();
}
