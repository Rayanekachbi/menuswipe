package fr.miage.menuswipe.importation.adapter.in.web;

import fr.miage.menuswipe.importation.domain.suivi.Import;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

/** Suivi d'un import : le front l'interroge jusqu'à ce que le statut ne soit plus EN_COURS. */
record ImportDto(
        long id,
        @Schema(description = "MARMITON, SEPT_CENT_CINQUANTE_G ou CUISINE_AZ") String site,
        @Schema(description = "EN_COURS, TERMINE ou ECHOUE") String statut,
        Instant debut,
        @Schema(description = "Absente tant que l'import est en cours", nullable = true) Instant fin,
        @Schema(description = "Recettes ajoutées au catalogue") int importees,
        @Schema(description = "Recettes déjà présentes (même URL, ou même nom et mêmes ingrédients)") int doublons,
        @Schema(description = "Pages sans recette exploitable") int rejetees,
        @Schema(description = "Pages illisibles ou recettes impossibles à enregistrer") int erreurs) {

    static ImportDto depuis(Import suivi) {
        return new ImportDto(suivi.id(), suivi.site().name(), suivi.statut().name(), suivi.debut(),
                suivi.fin().orElse(null), suivi.rapport().importees(), suivi.rapport().doublons(),
                suivi.rapport().rejetees(), suivi.rapport().erreurs());
    }
}
