package fr.miage.menuswipe.menu.domain;

import java.util.Objects;

/** Un repas d'une proposition ; {@code aventure} signale une recette jamais swipée imposée au menu. */
public record RepasPropose(RecetteCandidate candidate, boolean aventure) {

    public RepasPropose {
        Objects.requireNonNull(candidate, "La recette du repas est obligatoire.");
    }
}
