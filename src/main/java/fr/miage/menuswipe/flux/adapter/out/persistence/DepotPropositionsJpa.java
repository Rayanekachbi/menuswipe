package fr.miage.menuswipe.flux.adapter.out.persistence;

import fr.miage.menuswipe.flux.application.port.out.DepotPropositions;
import fr.miage.menuswipe.flux.domain.model.Proposition;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
public class DepotPropositionsJpa implements DepotPropositions {

    @PersistenceContext
    private EntityManager entites;

    private final FormatPersistanceFlux format;

    public DepotPropositionsJpa(FormatPersistanceFlux format) {
        this.format = Objects.requireNonNull(format);
    }

    @Override
    @Transactional
    public void enregistrer(Proposition proposition) {
        entites.persist(
                new PropositionJpa(
                        Objects.requireNonNull(proposition),
                        format
                )
        );

        entites.flush();
    }

    @Override
    public Optional<Proposition> trouverParId(String propositionId) {
        return Optional.ofNullable(
                entites.find(
                        PropositionJpa.class,
                        FormatPersistanceFlux.identifiant(propositionId)
                )
        ).map(proposition -> proposition.versDomaine(format));
    }

    @Override
    public Set<String> trouverRecetteIdsPresentees(String utilisateurId) {
        return entites.createQuery("""
                select distinct p.recetteId from PropositionJpa p
                where p.utilisateurId = :utilisateurId
                """, Long.class)
                .setParameter(
                        "utilisateurId",
                        FormatPersistanceFlux.identifiant(utilisateurId)
                )
                .getResultList()
                .stream()
                .map(String::valueOf)
                .collect(Collectors.toUnmodifiableSet());
    }
}