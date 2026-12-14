package fr.miage.menuswipe.menu.adapter.out.persistence;

import fr.miage.menuswipe.menu.application.port.out.MenuRepository;
import fr.miage.menuswipe.menu.domain.Menu;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class MenuPersistance implements MenuRepository {

    private final MenuJpaRepository menus;

    MenuPersistance(MenuJpaRepository menus) {
        this.menus = menus;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Menu> trouver(long utilisateurId) {
        return menus.findByUtilisateurId(utilisateurId)
                .map(menu -> new Menu(
                        menu.getRepas().stream().map(RepasJpa::getRecetteId).toList(),
                        menu.getNombrePersonnes(),
                        menu.getCreeLe()));
    }

    /**
     * Le menu existant est modifié sur place plutôt que supprimé puis recréé : Hibernate exécute les insertions
     * avant les suppressions, ce qui violerait l'unicité de utilisateur_id.
     */
    @Override
    @Transactional
    public boolean enregistrer(long utilisateurId, Menu menu) {
        Optional<MenuJpa> existant = menus.findByUtilisateurId(utilisateurId);
        MenuJpa ligne = existant.orElseGet(() -> new MenuJpa(utilisateurId));
        ligne.remplacer(menu.recettes(), menu.nombrePersonnes(), menu.valideLe());
        menus.save(ligne);
        return existant.isPresent();
    }

    @Override
    @Transactional
    public void supprimer(long utilisateurId) {
        menus.supprimerParUtilisateur(utilisateurId);
    }

    /** Une seule requête « delete from menu » : la base supprime les repas avec leur menu. */
    @Override
    @Transactional
    public void supprimerTous() {
        menus.deleteAllInBatch();
    }
}
