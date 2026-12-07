package fr.miage.menuswipe.comparaison.application.port.in;

import fr.miage.menuswipe.comparaison.domain.SelectionneurAlternatives;
import java.time.YearMonth;
import java.util.List;
import java.util.Objects;

public interface ConsulterComparaisons {

    RecettesDuMois lister(long utilisateurId);

    ComparaisonDuMois comparer(
            long utilisateurId,
            long recetteId,
            SelectionneurAlternatives.Priorite priorite);

    record RecettesDuMois(
            YearMonth mois,
            List<SelectionneurAlternatives.Recette> recettes) {

        public RecettesDuMois {
            Objects.requireNonNull(mois);
            recettes = List.copyOf(recettes);
        }
    }

    record ComparaisonDuMois(
            YearMonth mois,
            SelectionneurAlternatives.Comparaison resultat) {

        public ComparaisonDuMois {
            Objects.requireNonNull(mois);
            Objects.requireNonNull(resultat);
        }
    }

    /** Sera traduite en réponse HTTP 404 par l'adaptateur REST. */
    final class RessourceIntrouvable extends RuntimeException {
        private static final long serialVersionUID = 1L;

        public RessourceIntrouvable(String message) {
            super(message);
        }
    }
}