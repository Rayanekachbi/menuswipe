package fr.miage.menuswipe.importation.application.port.out;

import fr.miage.menuswipe.importation.domain.DonneesRecette;
import java.util.Optional;

/** Lecture du bloc JSON-LD {@code Recipe} d'une page. */
public interface ExtracteurRecette {

    /** Vide si la page ne contient aucun bloc {@code Recipe} lisible. */
    Optional<DonneesRecette> extraire(String page);
}
