package fr.miage.menuswipe.menu.domain;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Menu validé par l'utilisateur : un seul par utilisateur, remplacé à chaque validation.
 * Le nombre de personnes est figé à la validation : changer le profil ne modifie pas la liste de courses.
 *
 * @param recettes identifiants des recettes, une par repas ; une recette peut apparaître deux fois
 */
public record Menu(List<Long> recettes, int nombrePersonnes, Instant valideLe) {

    public Menu {
        recettes = List.copyOf(Objects.requireNonNull(recettes, "Les recettes du menu sont obligatoires."));
        LimitesMenu.verifierNombreRepas(recettes.size());
        LimitesMenu.verifierNombrePersonnes(nombrePersonnes);
        RegleRepetition.verifier(recettes);
        Objects.requireNonNull(valideLe, "La date de validation est obligatoire.");
    }
}
