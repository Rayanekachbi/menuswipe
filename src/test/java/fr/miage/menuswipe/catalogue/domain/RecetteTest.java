package fr.miage.menuswipe.catalogue.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

class RecetteTest {

    private static final Ingredient PATES = new Ingredient(1, "Pâtes", Unite.G, OptionalInt.of(500));

    @Test
    void portionsStrictementPositives() {
        assertThatThrownBy(() -> new Recette(1, "Pâtes", 0, List.of())).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void nomObligatoire() {
        assertThatThrownBy(() -> new Recette(1, " ", 4, List.of())).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void unIngredientUneSeuleFoisParRecette() {
        List<LigneRecette> lignes = List.of(new LigneRecette(PATES, 100), new LigneRecette(PATES, 200));

        assertThatThrownBy(() -> new Recette(1, "Pâtes", 4, lignes)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void lignesCopieesALaConstruction() {
        List<LigneRecette> lignes = new ArrayList<>(List.of(new LigneRecette(PATES, 100)));
        Recette recette = new Recette(1, "Pâtes", 4, lignes);

        lignes.clear();

        assertThat(recette.lignes()).hasSize(1);
    }

    @Test
    void quantiteStrictementPositive() {
        assertThatThrownBy(() -> new LigneRecette(PATES, 0)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void tailleDePaquetStrictementPositive() {
        assertThatThrownBy(() -> new Ingredient(1, "Pâtes", Unite.G, OptionalInt.of(0)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void ingredientSansFormatDeVenteAccepte() {
        assertThat(new Ingredient(2, "Oignon", Unite.PIECE, OptionalInt.empty()).taillePaquet()).isEmpty();
    }
}
