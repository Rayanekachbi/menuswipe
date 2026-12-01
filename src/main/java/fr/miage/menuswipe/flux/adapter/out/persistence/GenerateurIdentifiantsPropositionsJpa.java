package fr.miage.menuswipe.flux.adapter.out.persistence;

import fr.miage.menuswipe.flux.application.port.out.GenerateurIdentifiantsPropositions;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class GenerateurIdentifiantsPropositionsJpa
        implements GenerateurIdentifiantsPropositions {

    @PersistenceContext
    private EntityManager entites;

    @Override
    @Transactional
    public String prochainIdentifiant() {
        Number identifiant = (Number) entites.createNativeQuery(
                "SELECT nextval('flux_proposition_seq')"
        ).getSingleResult();

        return Long.toString(identifiant.longValue());
    }
}