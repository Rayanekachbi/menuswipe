package fr.miage.menuswipe.catalogue.application.port.out;

import fr.miage.menuswipe.catalogue.domain.Recette;
import java.util.Collection;
import java.util.List;

/** Accès aux recettes stockées. */
public interface CatalogueRepository {

    List<Recette> trouverRecettes(Collection<Long> identifiants);

    List<Long> identifiantsRecettes();
}
