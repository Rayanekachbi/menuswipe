package fr.miage.menuswipe.catalogue.adapter.in.web;

import fr.miage.menuswipe.catalogue.application.port.in.ConsulterEtiquettes;
import fr.miage.menuswipe.catalogue.domain.InformationsRecette;
import fr.miage.menuswipe.catalogue.domain.RecetteIntrouvableException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/recettes")
@Tag(name = "F4 - Import et étiquetage des recettes")
public class EtiquettesController {

    private final ConsulterEtiquettes etiquettes;

    public EtiquettesController(ConsulterEtiquettes etiquettes) {
        this.etiquettes = etiquettes;
    }

    @GetMapping("/{recetteId}/etiquettes")
    @Operation(
            summary = "Étiquettes, durée et photo d'une recette",
            description = """
                    Niveaux de 1 à 3 posés à l'import, par les règles sur les ingrédients (par défaut) ou par Laya.
                    Chaque valeur vaut null quand elle est inconnue : recette de démonstration, Laya indisponible
                    ou abstenu, page sans photo.
                    """
    )
    public EtiquettesDto etiquettes(@PathVariable("recetteId") @Positive long recetteId) {
        return etiquettes.informations(recetteId)
                .map(EtiquettesDto::depuis)
                .orElseThrow(() -> new RecetteIntrouvableException(recetteId));
    }

    public record EtiquettesDto(
            long recetteId,
            @Schema(description = "1 abordable, 2 moyen, 3 cher ($$$)", nullable = true, minimum = "1", maximum = "3")
            Integer niveauPrix,
            @Schema(description = "1 gourmand, 2 équilibré, 3 healthy", nullable = true, minimum = "1", maximum = "3")
            Integer niveauHealthy,
            @Schema(nullable = true, minimum = "1")
            Integer dureePreparationMinutes,
            @Schema(description = "Adresse de la photo du plat, sur le site d'origine", nullable = true)
            String photo
    ) {

        static EtiquettesDto depuis(InformationsRecette informations) {
            var etiquettes = informations.etiquettes();
            return new EtiquettesDto(
                    informations.recetteId(),
                    etiquettes.niveauPrix().isPresent() ? etiquettes.niveauPrix().getAsInt() : null,
                    etiquettes.niveauHealthy().isPresent() ? etiquettes.niveauHealthy().getAsInt() : null,
                    informations.dureePreparationMinutes().isPresent()
                            ? informations.dureePreparationMinutes().getAsInt() : null,
                    informations.photo().orElse(null));
        }
    }
}
