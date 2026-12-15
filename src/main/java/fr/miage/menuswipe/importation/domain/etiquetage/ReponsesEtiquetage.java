package fr.miage.menuswipe.importation.domain.etiquetage;

import java.util.Objects;

/** Réponses du modèle aux deux questions posées pour une recette. */
public record ReponsesEtiquetage(String modele, ReponseModele prix, ReponseModele healthy) {

    public ReponsesEtiquetage {
        if (modele == null || modele.isBlank()) {
            throw new IllegalArgumentException("Le nom du modèle qui a répondu est obligatoire.");
        }
        Objects.requireNonNull(prix);
        Objects.requireNonNull(healthy);
    }
}
