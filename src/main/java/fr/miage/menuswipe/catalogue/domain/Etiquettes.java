package fr.miage.menuswipe.catalogue.domain;

import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * Étiquettes indicatives d'une recette, posées par un modèle (F4).
 *
 * @param niveauPrix    1 abordable, 2 moyen, 3 cher ; absent si le modèle s'est abstenu
 * @param niveauHealthy 1 gourmand, 2 équilibré, 3 healthy ; absent si le modèle s'est abstenu
 * @param modele        modèle qui a répondu ; absent si aucun modèle n'a été consulté
 */
public record Etiquettes(OptionalInt niveauPrix, OptionalInt niveauHealthy, Optional<String> modele) {

    public static final int NIVEAU_MIN = 1;
    public static final int NIVEAU_MAX = 3;
    /** Longueur de la colonne modele_etiquetage : un nom trop long est refusé ici plutôt que par la base. */
    public static final int LONGUEUR_MODELE_MAX = 100;

    public Etiquettes {
        Objects.requireNonNull(niveauPrix, "Le niveau de prix doit être renseigné, même vide.");
        Objects.requireNonNull(niveauHealthy, "Le niveau healthy doit être renseigné, même vide.");
        Objects.requireNonNull(modele, "Le modèle doit être renseigné, même vide.");
        verifierNiveau(niveauPrix, "prix");
        verifierNiveau(niveauHealthy, "healthy");
        if (modele.isPresent() && modele.get().isBlank()) {
            throw new IllegalArgumentException("Le nom du modèle ne peut pas être vide.");
        }
        if (modele.isPresent() && modele.get().length() > LONGUEUR_MODELE_MAX) {
            throw new IllegalArgumentException(
                    "Le nom du modèle ne peut pas dépasser " + LONGUEUR_MODELE_MAX + " caractères.");
        }
        // une étiquette vient toujours d'un modèle : on doit pouvoir dire lequel
        if ((niveauPrix.isPresent() || niveauHealthy.isPresent()) && modele.isEmpty()) {
            throw new IllegalArgumentException("Une étiquette connue doit indiquer le modèle qui l'a posée.");
        }
    }

    /** Aucune étiquette : modèle indisponible ou pas encore consulté. */
    public static Etiquettes inconnues() {
        return new Etiquettes(OptionalInt.empty(), OptionalInt.empty(), Optional.empty());
    }

    private static void verifierNiveau(OptionalInt niveau, String nom) {
        if (niveau.isPresent() && (niveau.getAsInt() < NIVEAU_MIN || niveau.getAsInt() > NIVEAU_MAX)) {
            throw new IllegalArgumentException(
                    "Le niveau " + nom + " doit être compris entre " + NIVEAU_MIN + " et " + NIVEAU_MAX + ".");
        }
    }
}
