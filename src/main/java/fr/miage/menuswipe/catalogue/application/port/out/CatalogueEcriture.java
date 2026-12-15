package fr.miage.menuswipe.catalogue.application.port.out;

import fr.miage.menuswipe.catalogue.domain.CompositionRecette;
import fr.miage.menuswipe.catalogue.domain.Ingredient;
import fr.miage.menuswipe.catalogue.domain.NouvelleRecette;
import fr.miage.menuswipe.catalogue.domain.RecetteAjoutee;
import java.util.List;

/** Stockage des recettes ajoutées au catalogue. */
public interface CatalogueEcriture {

    List<Ingredient> ingredients();

    List<CompositionRecette> compositionsRecettesActives();

    boolean existeUrl(String url);

    /** Enregistre la recette et crée ses nouveaux ingrédients, en une seule transaction. */
    RecetteAjoutee enregistrer(NouvelleRecette recette);

    /** Supprime les recettes qui ont un lien, et leurs lignes ; les ingrédients restent. */
    void supprimerRecettesImportees();
}
