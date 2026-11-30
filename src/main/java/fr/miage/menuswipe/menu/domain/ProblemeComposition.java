package fr.miage.menuswipe.menu.domain;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Données d'une composition : choisir {@code nombreRepas − repasAventure.size()} repas parmi les candidates,
 * autour des repas aventure imposés, en maximisant Σ utilité − μ × restes.
 *
 * <p>Un problème construit est toujours réalisable : il y a assez de candidates pour remplir le menu.
 */
public record ProblemeComposition(List<RecetteCandidate> candidates, List<RecetteCandidate> repasAventure,
                                  int nombreRepas, int nombrePersonnes, double penaliteRestes) {

    public ProblemeComposition {
        candidates = List.copyOf(Objects.requireNonNull(candidates, "Les candidates sont obligatoires."));
        repasAventure = List.copyOf(Objects.requireNonNull(repasAventure, "Les repas aventure sont obligatoires."));
        LimitesMenu.verifierNombreRepas(nombreRepas);
        LimitesMenu.verifierNombrePersonnes(nombrePersonnes);
        if (!Double.isFinite(penaliteRestes) || penaliteRestes < 0) {
            throw new IllegalArgumentException("La pénalité des restes doit être positive ou nulle.");
        }
        if (repasAventure.size() > nombreRepas) {
            throw new RegleMenuEnfreinteException("Plus de repas aventure que de repas dans le menu.");
        }
        verifierRecettesDistinctes(candidates, repasAventure);
        verifierRealisable(candidates.size(), nombreRepas - repasAventure.size(),
                RegleRepetition.plafondPlatsRepetes(nombreRepas));
    }

    public int placesLibres() {
        return nombreRepas - repasAventure.size();
    }

    public int plafondRepetitions() {
        return RegleRepetition.plafondPlatsRepetes(nombreRepas);
    }

    private static void verifierRecettesDistinctes(List<RecetteCandidate> candidates,
                                                   List<RecetteCandidate> repasAventure) {
        Set<Long> vues = new HashSet<>();
        Stream.concat(candidates.stream(), repasAventure.stream()).forEach(candidate -> {
            if (!vues.add(candidate.id())) {
                throw new IllegalArgumentException("La recette " + candidate.id()
                        + " est donnée deux fois (candidate et aventure sont disjointes).");
            }
        });
    }

    /** Avec n candidates et un plafond P de plats répétés, on remplit au plus n + min(P, n) places. */
    private static void verifierRealisable(int nombreCandidates, int placesLibres, int plafondRepetitions) {
        int placesRemplissables = nombreCandidates + Math.min(plafondRepetitions, nombreCandidates);
        if (placesRemplissables < placesLibres) {
            throw new IllegalArgumentException("Pas assez de candidates (" + nombreCandidates + ") pour remplir "
                    + placesLibres + " places.");
        }
    }
}
