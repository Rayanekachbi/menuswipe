package fr.miage.menuswipe.catalogue.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import fr.miage.menuswipe.catalogue.domain.Ingredient;
import fr.miage.menuswipe.catalogue.domain.LigneRecette;
import fr.miage.menuswipe.catalogue.domain.Recette;
import fr.miage.menuswipe.catalogue.domain.Unite;
import jakarta.persistence.PersistenceException;
import java.util.List;
import java.util.OptionalInt;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(CataloguePersistance.class)
class CataloguePersistanceIT {

    private static final long PATES = 101;
    private static final long OIGNON = 102;
    private static final long CARBONARA = 201;
    private static final long SOUPE = 202;
    private static final long SANS_INGREDIENT = 203;

    @Autowired
    private CataloguePersistance persistance;

    @Autowired
    private TestEntityManager entites;

    @BeforeEach
    void catalogue() {
        sql("insert into ingredient (id, nom, unite, taille_paquet) values (" + PATES + ", 'Pâtes', 'G', 500)");
        sql("insert into ingredient (id, nom, unite) values (" + OIGNON + ", 'Oignon', 'PIECE')");
        sql("insert into recette (id, nom, portions, source) values (" + SOUPE + ", 'Soupe', 2, 'TEST')");
        sql("insert into recette (id, nom, portions, source) values (" + CARBONARA + ", 'Carbonara', 4, 'TEST')");
        sql("insert into recette (id, nom, portions, source) values (" + SANS_INGREDIENT + ", 'Vide', 1, 'TEST')");
        sql("insert into recette_ingredient (recette_id, ingredient_id, quantite) values (" + CARBONARA + ", " + OIGNON
                + ", 1)");
        sql("insert into recette_ingredient (recette_id, ingredient_id, quantite) values (" + CARBONARA + ", " + PATES
                + ", 400)");
        sql("insert into recette_ingredient (recette_id, ingredient_id, quantite) values (" + SOUPE + ", " + OIGNON
                + ", 2)");
        entites.flush();
        entites.clear();
    }

    @Test
    void recettesLuesAvecLeursIngredientsEtFormatsDeVente() {
        Recette carbonara = persistance.trouverRecettes(List.of(CARBONARA)).get(0);

        assertThat(carbonara.nom()).isEqualTo("Carbonara");
        assertThat(carbonara.portions()).isEqualTo(4);
        assertThat(carbonara.lignes()).extracting(LigneRecette::ingredient, LigneRecette::quantite).containsExactly(
                tuple(new Ingredient(PATES, "Pâtes", Unite.G, OptionalInt.of(500)), 400),
                tuple(new Ingredient(OIGNON, "Oignon", Unite.PIECE, OptionalInt.empty()), 1));
    }

    @Test
    void identifiantsInconnusIgnoresEtRecettesTrieesParIdentifiant() {
        List<Recette> recettes = persistance.trouverRecettes(List.of(SOUPE, 9999L, CARBONARA));

        assertThat(recettes).extracting(Recette::id).containsExactly(CARBONARA, SOUPE);
    }

    @Test
    void recetteSansIngredientLueAvecUneListeVide() {
        assertThat(persistance.trouverRecettes(List.of(SANS_INGREDIENT)).get(0).lignes()).isEmpty();
    }

    @Test
    void identifiantsDeToutesLesRecettesParOrdreCroissant() {
        assertThat(persistance.identifiantsRecettes()).containsExactly(CARBONARA, SOUPE, SANS_INGREDIENT);
    }

    @Test
    void laBaseRefuseUneQuantiteNulle() {
        assertThatThrownBy(() -> sql("insert into recette_ingredient (recette_id, ingredient_id, quantite) values ("
                + SOUPE + ", " + PATES + ", 0)"))
                .isInstanceOf(PersistenceException.class);
    }

    @Test
    void laBaseRefuseUneUniteInconnue() {
        assertThatThrownBy(() -> sql("insert into ingredient (id, nom, unite) values (103, 'Sel', 'KG')"))
                .isInstanceOf(PersistenceException.class);
    }

    private void sql(String instruction) {
        entites.getEntityManager().createNativeQuery(instruction).executeUpdate();
    }
}
