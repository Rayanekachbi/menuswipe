package fr.miage.menuswipe.catalogue.application.port.in;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Lecture du catalogue nécessaire au flux adaptatif. */
public interface ConsulterCatalogueFlux {

    /** Tous les ingrédients, même inutilisés, par identifiant numérique croissant. */
    List<Long> identifiantsIngredientsOrdonnes();

    /** Les recettes actives, avec leurs ingrédients, par identifiant croissant : les seules à proposer (F4). */
    List<FicheRecette> fichesRecettes();

    /**
     * Une recette, même inactive : une proposition faite avant sa mise de côté doit rester consultable.
     * Vide si aucune recette ne porte cet identifiant.
     */
    Optional<FicheRecette> ficheRecette(long id);

    record FicheRecette(long id, String nom, int portions,
                        String source, String url, Set<Long> ingredientIds) {
        public FicheRecette {
            ingredientIds = Set.copyOf(ingredientIds);
        }
    }
}
