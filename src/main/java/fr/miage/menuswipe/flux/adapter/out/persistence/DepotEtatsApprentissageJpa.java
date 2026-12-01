package fr.miage.menuswipe.flux.adapter.out.persistence;

import fr.miage.menuswipe.flux.application.port.out.DepotEtatsApprentissage;
import fr.miage.menuswipe.flux.domain.model.EtatLinUcb;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
public class DepotEtatsApprentissageJpa implements DepotEtatsApprentissage {

    @PersistenceContext
    private EntityManager entites;

    private final FormatPersistanceFlux format;

    public DepotEtatsApprentissageJpa(FormatPersistanceFlux format) {
        this.format = Objects.requireNonNull(format);
    }

    @Override
    public Optional<EtatLinUcb> trouverParUtilisateurId(String utilisateurId) {
        return Optional.ofNullable(
                entites.find(
                        EtatApprentissageJpa.class,
                        FormatPersistanceFlux.identifiant(utilisateurId)
                )
        ).map(etat -> etat.versDomaine(format));
    }

    @Override
    @Transactional
    public void enregistrer(String utilisateurId, EtatLinUcb etat) {
        Objects.requireNonNull(etat);

        long id = FormatPersistanceFlux.identifiant(utilisateurId);

        EtatApprentissageJpa ligne = entites.find(
                EtatApprentissageJpa.class,
                id
        );

        if (ligne == null) {
            entites.persist(
                    new EtatApprentissageJpa(id, etat, format)
            );
        } else {
            ligne.remplacer(etat, format);
        }

        entites.flush();
    }
}