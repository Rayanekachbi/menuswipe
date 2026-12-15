package fr.miage.menuswipe.menu.domain;

import fr.miage.menuswipe.catalogue.domain.Unite;
import java.util.Objects;

/** Quantité telle qu'on la lit dans une liste de courses : une valeur entière et son unité. */
public record QuantiteLisible(long valeur, Unite unite) {

    public QuantiteLisible {
        Objects.requireNonNull(unite, "L'unité est obligatoire.");
        if (valeur <= 0) {
            throw new IllegalArgumentException("La quantité lisible doit être strictement positive.");
        }
    }
}
