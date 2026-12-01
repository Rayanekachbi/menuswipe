package fr.miage.menuswipe.menu.domain;

import fr.miage.menuswipe.catalogue.domain.Recette;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Menu proposé, non enregistré : score = utilité totale − μ × restes.
 *
 * @param restes somme des fractions de paquet non utilisées, pour {@code nombrePersonnes} personnes
 */
public record PropositionMenu(List<RepasPropose> repas, int nombrePersonnes, double utiliteTotale,
                              double restes, double score) {

    public PropositionMenu {
        repas = List.copyOf(Objects.requireNonNull(repas, "Les repas sont obligatoires."));
        LimitesMenu.verifierNombreRepas(repas.size());
        LimitesMenu.verifierNombrePersonnes(nombrePersonnes);
    }

    /** Calcule utilité, restes et score d'un menu complet, avec le même calcul que la liste de courses. */
    public static PropositionMenu evaluer(List<RecetteCandidate> repasAventure, List<RecetteCandidate> repasChoisis,
                                          int nombrePersonnes, double penaliteRestes) {
        List<RepasPropose> repas = new ArrayList<>();
        repasAventure.forEach(candidate -> repas.add(new RepasPropose(candidate, true)));
        repasChoisis.forEach(candidate -> repas.add(new RepasPropose(candidate, false)));

        double utiliteTotale = repas.stream().mapToDouble(r -> r.candidate().utilite()).sum();
        List<Recette> recettes = repas.stream().map(r -> r.candidate().recette()).toList();
        double restes = ListeCourses.pour(recettes, nombrePersonnes).restes();
        return new PropositionMenu(repas, nombrePersonnes, utiliteTotale, restes,
                utiliteTotale - penaliteRestes * restes);
    }

    public List<Long> identifiantsRecettes() {
        return repas.stream().map(r -> r.candidate().id()).toList();
    }
}
