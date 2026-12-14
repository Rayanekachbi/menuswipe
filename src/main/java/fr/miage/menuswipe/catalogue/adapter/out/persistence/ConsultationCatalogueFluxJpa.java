package fr.miage.menuswipe.catalogue.adapter.out.persistence;

import fr.miage.menuswipe.catalogue.application.port.in.ConsulterCatalogueFlux;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** Projection de lecture : aucune règle LinUCB dans le module catalogue. */
@Repository
@Transactional(readOnly = true)
public class ConsultationCatalogueFluxJpa implements ConsulterCatalogueFlux {

    @PersistenceContext
    private EntityManager entites;

    @Override
    public List<Long> identifiantsIngredientsOrdonnes() {
        List<?> lignes = entites.createNativeQuery(
                "select id from ingredient order by id").getResultList();

        return lignes.stream()
                .map(id -> ((Number) id).longValue())
                .toList();
    }

    @Override
    public List<FicheRecette> fichesRecettes() {
        Map<Long, Set<Long>> ingredientsParRecette = new HashMap<>();

        List<?> associations = entites.createNativeQuery(
                "select ri.recette_id, ri.ingredient_id from recette_ingredient ri "
                        + "join recette r on r.id = ri.recette_id where r.active = true")
                .getResultList();

        for (Object association : associations) {
            Object[] ligne = (Object[]) association;
            long recetteId = ((Number) ligne[0]).longValue();
            long ingredientId = ((Number) ligne[1]).longValue();

            ingredientsParRecette
                    .computeIfAbsent(recetteId, id -> new HashSet<>())
                    .add(ingredientId);
        }

        List<?> lignes = entites.createNativeQuery(
                "select id, nom, portions, source, url from recette where active = true order by id")
                .getResultList();

        List<FicheRecette> resultat = new ArrayList<>();

        for (Object objet : lignes) {
            Object[] ligne = (Object[]) objet;
            long id = ((Number) ligne[0]).longValue();
            resultat.add(versFiche(ligne, ingredientsParRecette.getOrDefault(id, Set.of())));
        }

        return List.copyOf(resultat);
    }

    @Override
    public Optional<FicheRecette> ficheRecette(long id) {
        List<?> lignes = entites.createNativeQuery(
                "select id, nom, portions, source, url from recette where id = :id")
                .setParameter("id", id)
                .getResultList();
        if (lignes.isEmpty()) {
            return Optional.empty();
        }
        List<?> ingredients = entites.createNativeQuery(
                "select ingredient_id from recette_ingredient where recette_id = :id")
                .setParameter("id", id)
                .getResultList();
        Set<Long> ingredientIds = new HashSet<>();
        for (Object ingredientId : ingredients) {
            ingredientIds.add(((Number) ingredientId).longValue());
        }
        return Optional.of(versFiche((Object[]) lignes.get(0), ingredientIds));
    }

    private static FicheRecette versFiche(Object[] ligne, Set<Long> ingredientIds) {
        return new FicheRecette(
                ((Number) ligne[0]).longValue(),
                (String) ligne[1],
                ((Number) ligne[2]).intValue(),
                (String) ligne[3],
                (String) ligne[4],
                ingredientIds
        );
    }
}
