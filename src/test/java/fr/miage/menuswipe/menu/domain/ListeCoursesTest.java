package fr.miage.menuswipe.menu.domain;

import static fr.miage.menuswipe.menu.domain.ExempleFiche.CARBONARA;
import static fr.miage.menuswipe.menu.domain.ExempleFiche.CURRY;
import static fr.miage.menuswipe.menu.domain.ExempleFiche.GRATIN;
import static fr.miage.menuswipe.menu.domain.RecetteBuilder.ingredient;
import static fr.miage.menuswipe.menu.domain.RecetteBuilder.ingredientSansPaquet;
import static fr.miage.menuswipe.menu.domain.RecetteBuilder.recette;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import fr.miage.menuswipe.catalogue.domain.Ingredient;
import fr.miage.menuswipe.catalogue.domain.Recette;
import java.util.List;
import org.junit.jupiter.api.Test;

class ListeCoursesTest {

    private static final double PRECISION = 1e-12;
    private static final Ingredient OIGNON = ingredientSansPaquet(10, "Oignon");

    @Test
    void quantitesMisesALEchelleDuNombreDePersonnes() {
        ListeCourses liste = ListeCourses.pour(List.of(CARBONARA.recette()), 2);

        assertThat(ligne(liste, "Pâtes").quantite()).isEqualTo(200);
    }

    @Test
    void quantitesArrondiesALEntierSuperieur() {
        Recette recette = recette(1, "Pâtes au beurre").portions(4).avec(ingredient(1, "Pâtes", 500), 50).construire();

        assertThat(ligne(ListeCourses.pour(List.of(recette), 1), "Pâtes").quantite()).isEqualTo(13);
    }

    @Test
    void arrondiUneSeuleFoisSurLeTotalEtNonParRepas() {
        Recette soupe = recette(1, "Soupe").portions(2).avec(OIGNON, 1).construire();

        ListeCourses liste = ListeCourses.pour(List.of(soupe, soupe), 1);

        assertThat(ligne(liste, "Oignon").quantite()).as("⌈0,5 + 0,5⌉ et non ⌈0,5⌉ + ⌈0,5⌉").isEqualTo(1);
    }

    @Test
    void fractionsNonDecimalesSommeesExactement() {
        Recette soupe = recette(1, "Soupe").portions(3).avec(OIGNON, 1).construire();
        List<Recette> troisRepas = List.of(soupe, soupe, soupe);

        assertThat(ligne(ListeCourses.pour(troisRepas, 1), "Oignon").quantite()).isEqualTo(1);
        assertThat(ligne(ListeCourses.pour(troisRepas, 2), "Oignon").quantite()).isEqualTo(2);
    }

    @Test
    void quantitesDUnMemeIngredientSommeesSurTousLesRepas() {
        ListeCourses liste = ListeCourses.pour(List.of(CARBONARA.recette(), GRATIN.recette()), 4);

        assertThat(ligne(liste, "Pâtes").quantite()).isEqualTo(800);
    }

    @Test
    void paquetsEtRestesDeLExempleDeLaFiche() {
        ListeCourses liste = ListeCourses.pour(List.of(CARBONARA.recette(), GRATIN.recette()), 4);

        LigneCourses pates = ligne(liste, "Pâtes");
        assertThat(pates.nombrePaquets()).hasValue(2);
        assertThat(pates.reste()).isEqualTo(200);
        assertThat(pates.fractionRestante()).isCloseTo(0.4, within(PRECISION));
        assertThat(ligne(liste, "Crème fraîche").reste()).isZero();
        assertThat(ligne(liste, "Fromage râpé").fractionRestante()).isCloseTo(0.25, within(PRECISION));
        assertThat(liste.restes()).isCloseTo(0.65, within(PRECISION));
    }

    @Test
    void ingredientSansFormatDeVenteSansPaquetNiReste() {
        LigneCourses oignon = ligne(ListeCourses.pour(List.of(CURRY.recette()), 4), "Oignon");

        assertThat(oignon.nombrePaquets()).isEmpty();
        assertThat(oignon.reste()).isZero();
        assertThat(oignon.fractionRestante()).isZero();
    }

    @Test
    void lignesTrieesParNomDIngredient() {
        ListeCourses liste = ListeCourses.pour(List.of(CARBONARA.recette()), 4);

        assertThat(liste.lignes()).extracting(l -> l.ingredient().nom())
                .containsExactly("Crème fraîche", "Lardons", "Pâtes");
    }

    @Test
    void lesIngredientsAccentuesSontRangesALaFrancaise() {
        Recette quiche = recette(1, "Quiche").portions(4)
                .avec(ingredient(1, "Pâtes", 500), 100)
                .avec(ingredient(2, "Œuf", 6), 3)
                .avec(ingredient(3, "Épinards", 400), 300)
                .avec(ingredient(4, "Tomate", 1), 2)
                .construire();

        assertThat(ListeCourses.pour(List.of(quiche), 4).lignes()).extracting(l -> l.ingredient().nom())
                .containsExactly("Épinards", "Œuf", "Pâtes", "Tomate");
    }

    @Test
    void uneLigneDeCoursesDemandeUneQuantitePositive() {
        assertThatThrownBy(() -> new LigneCourses(OIGNON, 0)).isInstanceOf(IllegalArgumentException.class);
    }

    private static LigneCourses ligne(ListeCourses liste, String nomIngredient) {
        return liste.lignes().stream()
                .filter(l -> l.ingredient().nom().equals(nomIngredient))
                .findFirst()
                .orElseThrow();
    }
}
