package fr.miage.menuswipe.importation.adapter.in.web;

import fr.miage.menuswipe.importation.application.port.in.ConsulterImport;
import fr.miage.menuswipe.importation.application.port.in.ImporterRecettes;
import fr.miage.menuswipe.importation.application.port.in.SupprimerRecettesImportees;
import fr.miage.menuswipe.importation.domain.suivi.Import;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * API de F4 : lancer l'import d'un site, suivre son avancement, ou retirer tout ce que les imports ont ajouté.
 * Aucune logique métier ici.
 */
@RestController
@RequestMapping("/api/v1/imports")
@Tag(name = "Imports", description = "Import de recettes depuis des sites de cuisine (F4)")
class ImportsController {

    private final ImporterRecettes importer;
    private final ConsulterImport consulter;
    private final SupprimerRecettesImportees suppression;

    ImportsController(ImporterRecettes importer, ConsulterImport consulter, SupprimerRecettesImportees suppression) {
        this.importer = importer;
        this.consulter = consulter;
        this.suppression = suppression;
    }

    /** Le corps porte aussi l'identifiant : le front n'a pas accès à l'en-tête Location (CORS). */
    @PostMapping
    @Operation(summary = "Importer les 50 recettes suivantes d'un site, en arrière-plan")
    @ApiResponse(responseCode = "202", description = "Import lancé : suivre l'adresse donnée par Location")
    @ApiResponse(responseCode = "400", description = "Site absent ou inconnu")
    @ApiResponse(responseCode = "409", description = "Un import de ce site est déjà en cours")
    ResponseEntity<ImportDto> lancer(@Valid @RequestBody DemandeImportDto demande) {
        Import lance = importer.lancer(demande.site());
        URI suivi = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{importId}")
                .buildAndExpand(lance.id())
                .toUri();
        return ResponseEntity.accepted().location(suivi).body(ImportDto.depuis(lance));
    }

    @GetMapping("/{importId}")
    @Operation(summary = "Suivre un import : statut et compteurs")
    @ApiResponse(responseCode = "200", description = "État de l'import")
    @ApiResponse(responseCode = "400", description = "Identifiant invalide")
    @ApiResponse(responseCode = "404", description = "Import inconnu")
    ImportDto consulter(@PathVariable @Positive long importId) {
        return ImportDto.depuis(consulter.consulter(importId));
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer les recettes importées et l'historique des imports",
            description = "Les profils de goût et les menus de tous les utilisateurs, qui désignent ces recettes, "
                    + "sont effacés aussi. Les recettes de démonstration et les ingrédients restent.")
    @ApiResponse(responseCode = "204", description = "Recettes importées, imports et curseurs supprimés")
    @ApiResponse(responseCode = "409", description = "Un import est en cours")
    void supprimer() {
        suppression.supprimer();
    }
}
