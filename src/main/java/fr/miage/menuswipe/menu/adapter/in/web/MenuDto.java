package fr.miage.menuswipe.menu.adapter.in.web;

import fr.miage.menuswipe.catalogue.domain.Recette;
import fr.miage.menuswipe.menu.domain.MenuDetaille;
import java.time.Instant;
import java.util.List;

/** Menu enregistré de l'utilisateur, repas dans l'ordre de validation. */
record MenuDto(int nombrePersonnes, Instant valideLe, List<RepasDto> repas) {

    record RepasDto(long recetteId, String nom, int portions) {

        static RepasDto depuis(Recette recette) {
            return new RepasDto(recette.id(), recette.nom(), recette.portions());
        }
    }

    static MenuDto depuis(MenuDetaille menu) {
        return new MenuDto(menu.menu().nombrePersonnes(), menu.menu().valideLe(),
                menu.repas().stream().map(RepasDto::depuis).toList());
    }
}
