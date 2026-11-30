package fr.miage.menuswipe.menu.adapter.in.web;

import fr.miage.menuswipe.menu.domain.LimitesMenu;
import fr.miage.menuswipe.menu.domain.ParametresGeneration;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Corps de POST …/menu/apercus : ce que l'utilisateur a saisi avant de cliquer sur « Générer ». */
record DemandeApercuDto(
        @Schema(description = "Nombre de repas k", example = "7")
        @NotNull @Min(LimitesMenu.NOMBRE_REPAS_MIN) @Max(LimitesMenu.NOMBRE_REPAS_MAX)
        Integer nombreRepas,

        @Schema(description = "Nombre de personnes, prérempli depuis le profil", example = "2")
        @NotNull @Min(LimitesMenu.NOMBRE_PERSONNES_MIN) @Max(LimitesWeb.NOMBRE_PERSONNES_MAX)
        Integer nombrePersonnes,

        @Schema(description = "Repas aventure : 0 pour « Générer », 1 ou 2 pour « Générer avec de l'aventure »",
                example = "0", defaultValue = "0")
        @Min(0) @Max(LimitesMenu.NOMBRE_REPAS_AVENTURE_MAX)
        Integer nombreRepasAventure) {

    ParametresGeneration versDomaine() {
        return new ParametresGeneration(nombreRepas, nombrePersonnes,
                nombreRepasAventure == null ? 0 : nombreRepasAventure);
    }
}
