package fr.miage.menuswipe.importation.application.port.out;

import fr.miage.menuswipe.catalogue.domain.Etiquettes;
import fr.miage.menuswipe.importation.domain.etiquetage.RecetteAEtiqueter;

/**
 * Pose les étiquettes de prix et de santé d'une recette (pattern Strategy) : par règles sur les ingrédients
 * (par défaut), ou par le modèle Laya. La propriété {@code etiquetage.methode} choisit.
 */
public interface EtiqueteurRecette {

    /**
     * @throws fr.miage.menuswipe.importation.domain.etiquetage.EtiquetageIndisponibleException si le modèle
     *         ne répond pas
     */
    Etiquettes etiqueter(RecetteAEtiqueter recette);
}
