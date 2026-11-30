package fr.miage.menuswipe.catalogue.application.service;

import fr.miage.menuswipe.catalogue.application.port.in.ConsulterCatalogue;
import fr.miage.menuswipe.catalogue.application.port.out.CatalogueRepository;
import fr.miage.menuswipe.catalogue.domain.Recette;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Le catalogue est en lecture seule : le service relaie le stockage et protège les entrées. */
public final class CatalogueService implements ConsulterCatalogue {

    private final CatalogueRepository catalogue;

    public CatalogueService(CatalogueRepository catalogue) {
        this.catalogue = Objects.requireNonNull(catalogue);
    }

    @Override
    public List<Recette> recettes(Collection<Long> identifiants) {
        Objects.requireNonNull(identifiants, "Les identifiants sont obligatoires.");
        if (identifiants.isEmpty()) {
            return List.of();
        }
        return catalogue.trouverRecettes(Set.copyOf(identifiants));
    }

    @Override
    public List<Long> identifiantsRecettes() {
        return catalogue.identifiantsRecettes();
    }
}
