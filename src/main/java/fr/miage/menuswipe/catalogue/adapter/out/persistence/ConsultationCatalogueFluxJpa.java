package fr.miage.menuswipe.catalogue.adapter.out.persistence;

import fr.miage.menuswipe.catalogue.application.port.in.ConsulterCatalogueFlux;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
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
                "select recette_id, ingredient_id from recette_ingredient")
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
                "select id, nom, portions, source, url from recette order by id")
                .getResultList();

        List<FicheRecette> resultat = new ArrayList<>();

        for (Object objet : lignes) {
            Object[] ligne = (Object[]) objet;
            long id = ((Number) ligne[0]).longValue();

            resultat.add(new FicheRecette(
                    id,
                    (String) ligne[1],
                    ((Number) ligne[2]).intValue(),
                    (String) ligne[3],
                    (String) ligne[4],
                    ingredientsParRecette.getOrDefault(id, Set.of())
            ));
        }

        return List.copyOf(resultat);
    }
}