package fr.miage.menuswipe.catalogue.application.port.in;

import fr.miage.menuswipe.catalogue.domain.InformationsRecette;
import java.util.Optional;

/** Étiquettes et durée d'une recette, affichées sur sa carte dans le flux (F4). */
public interface ConsulterEtiquettes {

    /** Vide si aucune recette ne porte cet identifiant. */
    Optional<InformationsRecette> informations(long recetteId);
}
