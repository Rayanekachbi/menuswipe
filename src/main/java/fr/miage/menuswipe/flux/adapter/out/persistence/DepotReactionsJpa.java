package fr.miage.menuswipe.flux.adapter.out.persistence;

import fr.miage.menuswipe.flux.application.port.out.DepotReactions;
import fr.miage.menuswipe.flux.domain.model.Reaction;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
public class DepotReactionsJpa implements DepotReactions {

    @PersistenceContext
    private EntityManager entites;

    @Override
    public Optional<Reaction> trouverParPropositionId(String propositionId) {
        return entites.createQuery("""
                select r, p.utilisateurId
                from ReactionJpa r, PropositionJpa p
                where r.propositionId = p.id and p.id = :id
                """, Object[].class)
                .setParameter(
                        "id",
                        FormatPersistanceFlux.identifiant(propositionId)
                )
                .getResultList()
                .stream()
                .findFirst()
                .map(ligne ->
                        ((ReactionJpa) ligne[0]).versDomaine((Long) ligne[1])
                );
    }

    @Override
    @Transactional
    public void enregistrer(Reaction reaction) {
        Objects.requireNonNull(reaction);

        long utilisateurId = FormatPersistanceFlux.identifiant(
                reaction.utilisateurId()
        );
        long propositionId = FormatPersistanceFlux.identifiant(
                reaction.propositionId()
        );

        var proprietaires = entites.createQuery("""
                select p.utilisateurId
                from PropositionJpa p
                where p.id = :id
                """, Long.class)
                .setParameter("id", propositionId)
                .getResultList();

        if (proprietaires.isEmpty()
                || proprietaires.get(0).longValue() != utilisateurId) {
            throw new DataIntegrityViolationException(
                    "La proposition n'existe pas pour cet utilisateur."
            );
        }

        entites.persist(new ReactionJpa(reaction));
        entites.flush();
    }

    @Override
    public Set<String> trouverRecetteIdsAimees(String utilisateurId) {
        return entites.createQuery("""
                select distinct p.recetteId
                from ReactionJpa r, PropositionJpa p
                where r.propositionId = p.id
                  and p.utilisateurId = :utilisateurId
                  and r.type = 'AIME'
                  and not exists (
                    select r2.id
                    from ReactionJpa r2, PropositionJpa p2
                    where r2.propositionId = p2.id
                      and p2.utilisateurId = p.utilisateurId
                      and p2.recetteId = p.recetteId
                      and (
                        r2.enregistreeLe > r.enregistreeLe
                        or (
                            r2.enregistreeLe = r.enregistreeLe
                            and r2.id > r.id
                        )
                      )
                  )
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

    @Override
    public Map<String, Instant> trouverDernieresDatesParRecette(
            String utilisateurId
    ) {
        var lignes = entites.createQuery("""
                select p.recetteId, max(r.enregistreeLe)
                from ReactionJpa r, PropositionJpa p
                where r.propositionId = p.id
                  and p.utilisateurId = :utilisateurId
                group by p.recetteId
                """, Object[].class)
                .setParameter(
                        "utilisateurId",
                        FormatPersistanceFlux.identifiant(utilisateurId)
                )
                .getResultList();

        Map<String, Instant> resultat = new HashMap<>();

        for (Object[] ligne : lignes) {
            resultat.put(ligne[0].toString(), (Instant) ligne[1]);
        }

        return Map.copyOf(resultat);
    }

    @Override
    public Set<String> trouverRecetteIdsAimeesEntre(
            String utilisateurId,
            Instant debutInclus,
            Instant finIncluse
    ) {
        Objects.requireNonNull(debutInclus);
        Objects.requireNonNull(finIncluse);

        if (finIncluse.isBefore(debutInclus)) {
            throw new IllegalArgumentException(
                    "La fin doit suivre le début de la période."
            );
        }

        return entites.createQuery("""
                select distinct p.recetteId
                from ReactionJpa r, PropositionJpa p
                where r.propositionId = p.id
                  and p.utilisateurId = :utilisateurId
                  and r.type = 'AIME'
                  and r.enregistreeLe between :debut and :fin
                """, Long.class)
                .setParameter(
                        "utilisateurId",
                        FormatPersistanceFlux.identifiant(utilisateurId)
                )
                .setParameter("debut", debutInclus)
                .setParameter("fin", finIncluse)
                .getResultList()
                .stream()
                .map(String::valueOf)
                .collect(Collectors.toUnmodifiableSet());
    }
}