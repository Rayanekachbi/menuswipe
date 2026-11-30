package fr.miage.menuswipe.catalogue.adapter.out.persistence;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface RecetteJpaRepository extends JpaRepository<RecetteJpa, Long> {

    // une seule requête pour les recettes, leurs lignes et leurs ingrédients
    @Query("""
            select distinct r from RecetteJpa r
            left join fetch r.lignes l
            left join fetch l.ingredient
            where r.id in :identifiants
            """)
    List<RecetteJpa> trouverAvecIngredients(@Param("identifiants") Collection<Long> identifiants);

    @Query("select r.id from RecetteJpa r order by r.id")
    List<Long> identifiantsParOrdreCroissant();
}
