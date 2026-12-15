package fr.miage.menuswipe.importation.adapter.out.persistence;

import fr.miage.menuswipe.importation.application.port.out.DepotCurseurs;
import fr.miage.menuswipe.importation.domain.SiteSource;
import fr.miage.menuswipe.importation.domain.suivi.CurseurImport;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
class DepotCurseursJpa implements DepotCurseurs {

    @PersistenceContext
    private EntityManager entites;

    /** Un site jamais importé n'a pas de ligne : il repart du rang 0. */
    @Override
    public CurseurImport trouver(SiteSource site) {
        return Optional.ofNullable(entites.find(CurseurImportJpa.class, site.name()))
                .map(CurseurImportJpa::versDomaine)
                .orElseGet(() -> CurseurImport.depart(site));
    }

    @Override
    @Transactional
    public void enregistrer(CurseurImport curseur) {
        CurseurImportJpa enregistre = entites.find(CurseurImportJpa.class, curseur.site().name());
        if (enregistre == null) {
            entites.persist(new CurseurImportJpa(curseur));
        } else {
            enregistre.remplacer(curseur);
        }
    }

    @Override
    @Transactional
    public void supprimerTous() {
        entites.createQuery("delete from CurseurImportJpa").executeUpdate();
    }
}
