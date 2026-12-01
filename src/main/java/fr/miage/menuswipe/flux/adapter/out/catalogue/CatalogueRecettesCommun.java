package fr.miage.menuswipe.flux.adapter.out.catalogue;

import fr.miage.menuswipe.catalogue.application.port.in.ConsulterCatalogueFlux;
import fr.miage.menuswipe.flux.application.port.out.CatalogueRecettes;
import fr.miage.menuswipe.flux.domain.model.RecetteCatalogue;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/** Convertit la lecture du catalogue commun dans le format attendu par F1. */
public final class CatalogueRecettesCommun implements CatalogueRecettes {

    private final ConsulterCatalogueFlux catalogue;

    public CatalogueRecettesCommun(ConsulterCatalogueFlux catalogue) {
        this.catalogue = Objects.requireNonNull(catalogue);
    }

    @Override
    public List<String> listerIngredientIdsOrdonnes() {
        return catalogue.identifiantsIngredientsOrdonnes().stream()
                .map(String::valueOf)
                .toList();
    }

    @Override
    public List<RecetteCatalogue> listerRecettes() {
        return catalogue.fichesRecettes().stream()
                .map(recette -> new RecetteCatalogue(
                        Long.toString(recette.id()),
                        recette.nom(),
                        recette.portions(),
                        recette.source(),
                        recette.url(),
                        recette.ingredientIds().stream()
                                .map(String::valueOf)
                                .collect(Collectors.toSet())
                ))
                .toList();
    }
}