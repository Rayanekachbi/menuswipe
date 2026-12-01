package fr.miage.menuswipe.menu.adapter.in.web;

import fr.miage.menuswipe.menu.application.port.in.ConsulterMenu;
import fr.miage.menuswipe.menu.application.port.in.EnregistrerMenu;
import fr.miage.menuswipe.menu.application.port.in.GenererMenu;
import fr.miage.menuswipe.menu.application.port.in.ResultatEnregistrement;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/** API de F2 : le menu courant de l'utilisateur, ses aperçus et sa liste de courses. Aucune logique métier ici. */
@RestController
@RequestMapping("/api/v1/utilisateurs/{utilisateurId}/menu")
@Tag(name = "Menu", description = "Composition du menu (F2)")
class MenuController {

    private final GenererMenu genererMenu;
    private final EnregistrerMenu enregistrerMenu;
    private final ConsulterMenu consulterMenu;

    MenuController(GenererMenu genererMenu, EnregistrerMenu enregistrerMenu, ConsulterMenu consulterMenu) {
        this.genererMenu = genererMenu;
        this.enregistrerMenu = enregistrerMenu;
        this.consulterMenu = consulterMenu;
    }

    @PostMapping("/apercus")
    @Operation(summary = "Calculer une proposition de menu, sans l'enregistrer")
    @ApiResponse(responseCode = "200", description = "Proposition calculée")
    @ApiResponse(responseCode = "400", description = "Paramètres invalides")
    @ApiResponse(responseCode = "404", description = "Utilisateur inconnu")
    @ApiResponse(responseCode = "409",
            description = "Moins de 15 recettes aimées, ou pas assez de recettes jamais swipées pour l'aventure")
    PropositionMenuDto apercu(@PathVariable long utilisateurId, @Valid @RequestBody DemandeApercuDto demande) {
        return PropositionMenuDto.depuis(genererMenu.generer(utilisateurId, demande.versDomaine()));
    }

    @PutMapping
    @Operation(summary = "Valider un menu : il remplace le menu existant")
    @ApiResponse(responseCode = "201", description = "Premier menu de l'utilisateur")
    @ApiResponse(responseCode = "200", description = "Menu existant remplacé")
    @ApiResponse(responseCode = "400", description = "Menu invalide ou recette inconnue")
    @ApiResponse(responseCode = "404", description = "Utilisateur inconnu")
    ResponseEntity<MenuDto> valider(@PathVariable long utilisateurId, @Valid @RequestBody MenuAValiderDto menu) {
        ResultatEnregistrement resultat = enregistrerMenu.enregistrer(utilisateurId, menu.recettes(),
                menu.nombrePersonnes());
        MenuDto corps = MenuDto.depuis(consulterMenu.menu(utilisateurId));
        if (resultat.cree()) {
            return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentRequestUri().build().toUri())
                    .body(corps);
        }
        return ResponseEntity.ok(corps);
    }

    @GetMapping
    @Operation(summary = "Consulter le menu validé")
    @ApiResponse(responseCode = "200", description = "Menu de l'utilisateur")
    @ApiResponse(responseCode = "404", description = "Utilisateur inconnu ou aucun menu validé")
    MenuDto menu(@PathVariable long utilisateurId) {
        return MenuDto.depuis(consulterMenu.menu(utilisateurId));
    }

    @GetMapping("/liste-courses")
    @Operation(summary = "Liste de courses du menu validé, recalculée à chaque appel")
    @ApiResponse(responseCode = "200", description = "Liste de courses")
    @ApiResponse(responseCode = "404", description = "Utilisateur inconnu ou aucun menu validé")
    ListeCoursesDto listeCourses(@PathVariable long utilisateurId) {
        return ListeCoursesDto.depuis(consulterMenu.listeCourses(utilisateurId));
    }
}
