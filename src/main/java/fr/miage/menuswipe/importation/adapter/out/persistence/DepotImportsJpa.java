package fr.miage.menuswipe.importation.adapter.out.persistence;

import fr.miage.menuswipe.importation.application.port.out.DepotImports;
import fr.miage.menuswipe.importation.domain.SiteSource;
import fr.miage.menuswipe.importation.domain.suivi.Import;
import fr.miage.menuswipe.importation.domain.suivi.ImportIntrouvableException;
import fr.miage.menuswipe.importation.domain.suivi.StatutImport;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
class DepotImportsJpa implements DepotImports {

    @PersistenceContext
    private EntityManager entites;

    @Override
    @Transactional
    public Import creer(SiteSource site, Instant debut) {
        ImportRecettesJpa cree = new ImportRecettesJpa(Objects.requireNonNull(site), Objects.requireNonNull(debut));
        // identité générée par la base : persist insère tout de suite, l'identifiant est donc connu
        entites.persist(cree);
        return cree.versDomaine();
    }

    @Override
    public Optional<Import> trouver(long id) {
        return Optional.ofNullable(entites.find(ImportRecettesJpa.class, id)).map(ImportRecettesJpa::versDomaine);
    }

    @Override
    public boolean existeEnCours(SiteSource site) {
        return entites.createQuery("""
                        select count(i) from ImportRecettesJpa i
                        where i.site = :site and i.statut = :statut
                        """, Long.class)
                .setParameter("site", site.name())
                .setParameter("statut", StatutImport.EN_COURS.name())
                .getSingleResult() > 0;
    }

    @Override
    public List<Import> trouverEnCours() {
        return entites.createQuery("""
                        select i from ImportRecettesJpa i where i.statut = :statut order by i.id
                        """, ImportRecettesJpa.class)
                .setParameter("statut", StatutImport.EN_COURS.name())
                .getResultList().stream()
                .map(ImportRecettesJpa::versDomaine)
                .toList();
    }

    @Override
    @Transactional
    public void enregistrer(Import suivi) {
        ImportRecettesJpa enregistre = entites.find(ImportRecettesJpa.class, suivi.id());
        if (enregistre == null) {
            throw new ImportIntrouvableException(suivi.id());
        }
        enregistre.remplacer(suivi);
    }

    @Override
    @Transactional
    public void supprimerTous() {
        entites.createQuery("delete from ImportRecettesJpa").executeUpdate();
    }
}
