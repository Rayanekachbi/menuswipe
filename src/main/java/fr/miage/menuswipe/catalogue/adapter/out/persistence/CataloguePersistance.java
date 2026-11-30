package fr.miage.menuswipe.catalogue.adapter.out.persistence;

import fr.miage.menuswipe.catalogue.application.port.out.CatalogueRepository;
import fr.miage.menuswipe.catalogue.domain.Ingredient;
import fr.miage.menuswipe.catalogue.domain.LigneRecette;
import fr.miage.menuswipe.catalogue.domain.Recette;
import fr.miage.menuswipe.catalogue.domain.Unite;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalInt;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Adaptateur JPA du catalogue : convertit les lignes de la base en objets du domaine. */
@Component
class CataloguePersistance implements CatalogueRepository {

    private final RecetteJpaRepository recettes;

    CataloguePersistance(RecetteJpaRepository recettes) {
        this.recettes = recettes;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Recette> trouverRecettes(Collection<Long> identifiants) {
        return recettes.trouverAvecIngredients(identifiants).stream()
                .map(CataloguePersistance::versDomaine)
                .sorted(Comparator.comparingLong(Recette::id))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> identifiantsRecettes() {
        return recettes.identifiantsParOrdreCroissant();
    }

    private static Recette versDomaine(RecetteJpa recette) {
        List<LigneRecette> lignes = recette.getLignes().stream()
                .map(ligne -> new LigneRecette(versDomaine(ligne.getIngredient()), ligne.getQuantite()))
                .sorted(Comparator.comparingLong(ligne -> ligne.ingredient().id()))
                .toList();
        return new Recette(recette.getId(), recette.getNom(), recette.getPortions(), lignes);
    }

    private static Ingredient versDomaine(IngredientJpa ingredient) {
        OptionalInt taillePaquet = ingredient.getTaillePaquet() == null
                ? OptionalInt.empty()
                : OptionalInt.of(ingredient.getTaillePaquet());
        return new Ingredient(ingredient.getId(), ingredient.getNom(), Unite.valueOf(ingredient.getUnite()), taillePaquet);
    }
}
