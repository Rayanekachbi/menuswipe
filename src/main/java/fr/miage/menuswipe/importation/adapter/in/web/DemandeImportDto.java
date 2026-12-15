package fr.miage.menuswipe.importation.adapter.in.web;

import fr.miage.menuswipe.importation.domain.SiteSource;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/** Corps de {@code POST /api/v1/imports} : le site dont on importe les recettes suivantes. */
record DemandeImportDto(
        @NotNull
        @Schema(description = "Site à importer", example = "MARMITON")
        SiteSource site) {
}
