package fr.miage.menuswipe.menu.adapter.in.web;

import fr.miage.menuswipe.menu.domain.LimitesMenu;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Corps de PUT …/menu : la proposition que l'utilisateur valide. */
record MenuAValiderDto(
        @Schema(description = "Identifiants des recettes, une par repas ; une recette peut apparaître deux fois",
                example = "[1, 2, 2, 5]")
        @NotEmpty @Size(max = LimitesMenu.NOMBRE_REPAS_MAX)
        List<@NotNull Long> recettes,

        @Schema(example = "2")
        @NotNull @Min(LimitesMenu.NOMBRE_PERSONNES_MIN) @Max(LimitesWeb.NOMBRE_PERSONNES_MAX)
        Integer nombrePersonnes) {
}
