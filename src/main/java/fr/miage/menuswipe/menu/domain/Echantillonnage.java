package fr.miage.menuswipe.menu.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;

/** Tirage uniforme sans remise, par mélange de Fisher-Yates partiel : O(taille) échanges. */
public final class Echantillonnage {

    private Echantillonnage() {
    }

    /**
     * Tire {@code taille} éléments distincts de {@code population}, chaque sous-ensemble ayant la même probabilité.
     * Le générateur est un paramètre : une graine fixe rend le tirage reproductible en test.
     */
    public static <T> List<T> tirerSansRemise(List<T> population, int taille, RandomGenerator alea) {
        Objects.requireNonNull(population, "La population est obligatoire.");
        Objects.requireNonNull(alea, "Le générateur aléatoire est obligatoire.");
        if (taille < 0 || taille > population.size()) {
            throw new IllegalArgumentException("Impossible de tirer " + taille + " éléments parmi "
                    + population.size() + ".");
        }
        List<T> melange = new ArrayList<>(population);
        for (int i = 0; i < taille; i++) {
            Collections.swap(melange, i, i + alea.nextInt(melange.size() - i));
        }
        return List.copyOf(melange.subList(0, taille));
    }
}
