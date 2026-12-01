package fr.miage.menuswipe.catalogue.application.port.in;

import java.util.List;
import java.util.Set;

/** Lecture du catalogue nécessaire au flux adaptatif. */
public interface ConsulterCatalogueFlux {

    /** Tous les ingrédients, même inutilisés, par identifiant numérique croissant. */
    List<Long> identifiantsIngredientsOrdonnes();

    /** Toutes les recettes, avec leurs ingrédients, par identifiant croissant. */
    List<FicheRecette> fichesRecettes();

    record FicheRecette(long id, String nom, int portions,
                        String source, String url, Set<Long> ingredientIds) {
        public FicheRecette {
            ingredientIds = Set.copyOf(ingredientIds);
        }
    }
}