package fr.miage.menuswipe.catalogue.application.port.in;

import fr.miage.menuswipe.catalogue.domain.Recette;
import java.util.Collection;
import java.util.List;

/** Lecture du catalogue de recettes, utilisée par les autres modules. */
public interface ConsulterCatalogue {

    /** Recettes demandées, avec leurs ingrédients ; les identifiants inconnus sont ignorés. */
    List<Recette> recettes(Collection<Long> identifiants);

    /** Identifiants de toutes les recettes, par ordre croissant. */
    List<Long> identifiantsRecettes();
}
