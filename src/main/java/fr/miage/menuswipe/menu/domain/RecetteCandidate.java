package fr.miage.menuswipe.menu.domain;

import fr.miage.menuswipe.catalogue.domain.Recette;
import java.util.Objects;

/**
 * Recette qui peut entrer dans le menu, avec la note que lui donne F1.
 *
 * @param utilite estimation par F1 du plaisir de l'utilisateur, dans [0 ; 1]
 */
public record RecetteCandidate(Recette recette, double utilite) {

    public static final double UTILITE_MIN = 0;
    public static final double UTILITE_MAX = 1;

    public RecetteCandidate {
        Objects.requireNonNull(recette, "La recette est obligatoire.");
        if (!(utilite >= UTILITE_MIN && utilite <= UTILITE_MAX)) {
            throw new IllegalArgumentException("L'utilité de la recette " + recette.id()
                    + " doit être dans [0 ; 1] (reçu : " + utilite + ").");
        }
    }

    public long id() {
        return recette.id();
    }
}
