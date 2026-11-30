package fr.miage.menuswipe.menu.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Recherche exhaustive, gardée dans les tests comme référence (fiche F2, « Alternatives écartées ») :
 * elle énumère tous les menus permis par la règle de répétition et évalue chacun avec le même calcul que la
 * liste de courses. Trop lente pour l'application, mais simple au point d'être évidemment juste.
 */
final class ComposeurExhaustif implements ComposeurMenu {

    @Override
    public PropositionMenu composer(ProblemeComposition probleme) {
        Enumeration enumeration = new Enumeration(probleme);
        enumeration.enumerer(0, probleme.placesLibres(), 0);
        return enumeration.meilleure;
    }

    private static final class Enumeration {

        private final ProblemeComposition probleme;
        private final int[] occurrences;
        private PropositionMenu meilleure;

        Enumeration(ProblemeComposition probleme) {
            this.probleme = probleme;
            this.occurrences = new int[probleme.candidates().size()];
        }

        /** Choisit 0, 1 ou 2 occurrences pour la candidate {@code rang}, puis passe à la suivante. */
        void enumerer(int rang, int placesRestantes, int platsRepetes) {
            if (rang == occurrences.length) {
                if (placesRestantes == 0) {
                    evaluer();
                }
                return;
            }
            for (int nombre = 0; nombre <= Math.min(RegleRepetition.OCCURRENCES_MAX, placesRestantes); nombre++) {
                int repetes = nombre == RegleRepetition.OCCURRENCES_MAX ? platsRepetes + 1 : platsRepetes;
                if (repetes <= probleme.plafondRepetitions()) {
                    occurrences[rang] = nombre;
                    enumerer(rang + 1, placesRestantes - nombre, repetes);
                }
            }
            occurrences[rang] = 0;
        }

        private void evaluer() {
            List<RecetteCandidate> choisies = new ArrayList<>();
            for (int rang = 0; rang < occurrences.length; rang++) {
                for (int i = 0; i < occurrences[rang]; i++) {
                    choisies.add(probleme.candidates().get(rang));
                }
            }
            PropositionMenu proposition = PropositionMenu.evaluer(probleme.repasAventure(), choisies,
                    probleme.nombrePersonnes(), probleme.penaliteRestes());
            if (meilleure == null || proposition.score() > meilleure.score()) {
                meilleure = proposition;
            }
        }
    }
}
