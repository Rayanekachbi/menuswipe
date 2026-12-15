package fr.miage.menuswipe.importation.domain.etiquetage;

import fr.miage.menuswipe.catalogue.domain.Etiquettes;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;

/**
 * Règle d'abstention (F4, étape 7) : mieux vaut aucune pastille qu'une pastille fausse.
 *
 * <p>Le niveau reste inconnu si le modèle s'abstient, s'il hésite (ensemble de prédiction de plus
 * d'une option, ou vide, ou qui ne contient pas l'option retenue), ou si l'option retenue n'est pas
 * l'un des niveaux 1, 2 ou 3.
 */
public final class ReglesAbstention {

    private ReglesAbstention() {
    }

    public static OptionalInt niveau(ReponseModele reponse) {
        if (reponse.abstention() || reponse.choix().isEmpty()) {
            return OptionalInt.empty();
        }
        String choix = reponse.choix().get().strip();
        Optional<Set<String>> ensemble = reponse.ensemblePrediction();
        if (ensemble.isPresent() && !ensemble.get().equals(Set.of(choix))) {
            return OptionalInt.empty();
        }
        return niveauConnu(choix);
    }

    /** Le modèle est noté même s'il s'est abstenu : on sait ainsi qu'il a été consulté. */
    public static Etiquettes etiquettes(ReponsesEtiquetage reponses) {
        return new Etiquettes(niveau(reponses.prix()), niveau(reponses.healthy()), Optional.of(reponses.modele()));
    }

    private static OptionalInt niveauConnu(String choix) {
        try {
            int niveau = Integer.parseInt(choix);
            return niveau >= Etiquettes.NIVEAU_MIN && niveau <= Etiquettes.NIVEAU_MAX
                    ? OptionalInt.of(niveau) : OptionalInt.empty();
        } catch (NumberFormatException e) {
            return OptionalInt.empty();
        }
    }
}
