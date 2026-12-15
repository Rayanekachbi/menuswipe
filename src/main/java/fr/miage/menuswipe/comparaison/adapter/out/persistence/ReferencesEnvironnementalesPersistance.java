package fr.miage.menuswipe.comparaison.adapter.out.persistence;

import fr.miage.menuswipe.comparaison.application.port.out.LireReferencesEnvironnementales;
import jakarta.persistence.EntityManager;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class ReferencesEnvironnementalesPersistance
        implements LireReferencesEnvironnementales {

    private final EntityManager entites;

    ReferencesEnvironnementalesPersistance(EntityManager entites) {
        this.entites = entites;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, Reference> lire(Set<Long> ingredientIds) {
        Set<Long> ids = Set.copyOf(ingredientIds);

        if (ids.isEmpty()) {
            return Map.of();
        }

        return entites.createQuery("""
                select distinct r from ReferenceEnvironnementale r
                left join fetch r.moisDeSaison
                where r.ingredientId in :ids
                """, ReferenceEnvironnementaleJpa.class)
                .setParameter("ids", ids)
                .getResultList()
                .stream()
                .collect(Collectors.toUnmodifiableMap(
                        ReferenceEnvironnementaleJpa::getIngredientId,
                        ReferenceEnvironnementaleJpa::versReference));
    }
}