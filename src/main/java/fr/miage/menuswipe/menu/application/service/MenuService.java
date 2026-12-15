package fr.miage.menuswipe.menu.application.service;

import fr.miage.menuswipe.catalogue.application.port.in.ConsulterCatalogue;
import fr.miage.menuswipe.catalogue.domain.Recette;
import fr.miage.menuswipe.menu.application.port.in.ConsulterMenu;
import fr.miage.menuswipe.menu.application.port.in.EnregistrerMenu;
import fr.miage.menuswipe.menu.application.port.in.ResultatEnregistrement;
import fr.miage.menuswipe.menu.application.port.in.SupprimerMenu;
import fr.miage.menuswipe.menu.application.port.out.MenuRepository;
import fr.miage.menuswipe.menu.domain.ListeCourses;
import fr.miage.menuswipe.menu.domain.Menu;
import fr.miage.menuswipe.menu.domain.MenuDetaille;
import fr.miage.menuswipe.menu.domain.MenuIntrouvableException;
import fr.miage.menuswipe.menu.domain.RecettesInconnuesException;
import fr.miage.menuswipe.utilisateur.application.port.in.ConsulterUtilisateurs;
import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Enregistrement et consultation du menu validé (fiche F2, déroulement principal, étapes 4 et 5), et sa
 * suppression pour repartir de zéro (F4).
 */
public final class MenuService implements EnregistrerMenu, ConsulterMenu, SupprimerMenu {

    private final Socle socle;
    private final MenuRepository menus;
    private final Clock horloge;

    public MenuService(ConsulterUtilisateurs utilisateurs, ConsulterCatalogue catalogue,
                       MenuRepository menus, Clock horloge) {
        this.socle = new Socle(utilisateurs, catalogue);
        this.menus = Objects.requireNonNull(menus);
        this.horloge = Objects.requireNonNull(horloge);
    }

    @Override
    public ResultatEnregistrement enregistrer(long utilisateurId, List<Long> recettes, int nombrePersonnes) {
        socle.verifierUtilisateur(utilisateurId);
        Menu menu = new Menu(recettes, nombrePersonnes, horloge.instant());

        Map<Long, Recette> connues = socle.recettesParIdentifiant(menu.recettes());
        List<Long> inconnues = menu.recettes().stream().distinct().filter(id -> !connues.containsKey(id)).toList();
        if (!inconnues.isEmpty()) {
            throw new RecettesInconnuesException(inconnues);
        }

        boolean remplace = menus.enregistrer(utilisateurId, menu);
        return new ResultatEnregistrement(menu, !remplace);
    }

    @Override
    public MenuDetaille menu(long utilisateurId) {
        socle.verifierUtilisateur(utilisateurId);
        Menu menu = menus.trouver(utilisateurId).orElseThrow(() -> new MenuIntrouvableException(utilisateurId));
        Map<Long, Recette> recettes = socle.recettesParIdentifiant(menu.recettes());
        // les clés étrangères garantissent que les recettes d'un menu enregistré existent
        List<Recette> repas = menu.recettes().stream().map(recettes::get).toList();
        return new MenuDetaille(menu, repas);
    }

    @Override
    public ListeCourses listeCourses(long utilisateurId) {
        return menu(utilisateurId).listeCourses();
    }

    @Override
    public void supprimer(long utilisateurId) {
        socle.verifierUtilisateur(utilisateurId);
        menus.supprimer(utilisateurId);
    }

    @Override
    public void supprimerTous() {
        menus.supprimerTous();
    }
}
