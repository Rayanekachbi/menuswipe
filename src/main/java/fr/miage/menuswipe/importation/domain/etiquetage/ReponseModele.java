package fr.miage.menuswipe.importation.domain.etiquetage;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Réponse du modèle à une question à choix.
 *
 * @param choix              clé de l'option retenue (« 1 », « 2 » ou « 3 ») ; absente si le modèle n'a rien retenu
 * @param ensemblePrediction ensemble des options plausibles (prédiction conforme), si le modèle en fournit un
 * @param abstention         vrai si le modèle déclare s'abstenir
 */
public record ReponseModele(Optional<String> choix, Optional<Set<String>> ensemblePrediction, boolean abstention) {

    public ReponseModele {
        Objects.requireNonNull(choix);
        ensemblePrediction = Objects.requireNonNull(ensemblePrediction).map(Set::copyOf);
    }
}
