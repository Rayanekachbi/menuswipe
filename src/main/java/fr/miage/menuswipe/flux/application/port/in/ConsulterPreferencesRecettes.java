package fr.miage.menuswipe.flux.application.port.in;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface ConsulterPreferencesRecettes {

    /**
     * Identifiants des recettes dont la dernière réaction
     * de cet utilisateur est AIME.
     */
    Set<String> trouverRecettesAimees(String utilisateurId);

    /**
     * Identifiants des recettes du catalogue pour lesquelles
     * aucune proposition n'a été enregistrée pour cet utilisateur.
     */
    Set<String> trouverRecettesJamaisPresentees(String utilisateurId);

    /**
     * Calcule les utilités en une seule demande.
     * Chaque recette demandée reçoit une valeur finie entre 0 et 1,
     * sans bonus d'exploration et avec lienSemaine égal à zéro.
     * Cette lecture ne modifie pas le modèle ni les propositions.
     */
    Map<String, Double> estimerUtilites(
            String utilisateurId,
            List<String> recetteIds
    );
}