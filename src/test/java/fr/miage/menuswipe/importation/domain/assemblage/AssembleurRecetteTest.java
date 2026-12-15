package fr.miage.menuswipe.importation.domain.assemblage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.miage.menuswipe.catalogue.domain.Ingredient;
import fr.miage.menuswipe.catalogue.domain.IngredientDemande;
import fr.miage.menuswipe.catalogue.domain.Unite;
import fr.miage.menuswipe.importation.domain.RecetteExtraite;
import fr.miage.menuswipe.importation.domain.RecetteRejeteeException;
import fr.miage.menuswipe.importation.domain.rapprochement.Rapprocheur;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import org.junit.jupiter.api.Test;

class AssembleurRecetteTest {

    private static final Ingredient HUILE = new Ingredient(1, "Huile d'olive", Unite.ML, OptionalInt.empty());
    private static final Ingredient TOMATE = new Ingredient(2, "Tomate", Unite.PIECE, OptionalInt.empty());
    private static final Ingredient POULET = new Ingredient(3, "Poulet", Unite.G, OptionalInt.of(500));

    private final AssembleurRecette assembleur = new AssembleurRecette(new Rapprocheur(List.of(HUILE, TOMATE, POULET)));

    @Test
    void convertitLaCuillereDansLUniteDeLIngredient() {
        RecetteAssemblee recette = assembleur.assembler(recette("2 c. à soupe d'huile d'olive"));

        assertThat(recette.lignes()).containsExactly(
                new LigneAssemblee(new IngredientDemande.Existant(1), "Huile d'olive", 30));
        assertThat(recette.aVerifier()).isEmpty();
    }

    @Test
    void creeLesIngredientsInconnusDansLUniteDeLaLigne() {
        RecetteAssemblee recette = assembleur.assembler(recette("1 pincée de sel", "3 tomates cerises"));

        assertThat(recette.lignes()).containsExactly(
                new LigneAssemblee(new IngredientDemande.Nouveau("Sel", Unite.PINCEE), "Sel", 1),
                new LigneAssemblee(new IngredientDemande.Nouveau("Tomates cerises", Unite.PIECE), "Tomates cerises", 3));
        assertThat(recette.ingredientsSiTousExistants()).isEmpty();
    }

    @Test
    void additionneLesLignesDuMemeIngredient() {
        RecetteAssemblee recette = assembleur.assembler(recette(
                "1 c. à soupe d'huile d'olive", "10 ml d'huile d'olive", "sel", "1 pincée de sel"));

        assertThat(recette.lignes()).containsExactly(
                new LigneAssemblee(new IngredientDemande.Existant(1), "Huile d'olive", 25),
                new LigneAssemblee(new IngredientDemande.Nouveau("Sel", Unite.PINCEE), "Sel", 2));
    }

    @Test
    void convertitApproximativementEntrePiecesEtGrammesEtLeSignale() {
        // « 1 poulet » se compte à la pièce, mais le poulet du catalogue est en grammes : 1 pièce ≈ 100 g
        RecetteAssemblee recette = assembleur.assembler(recette("1 poulet à rôtir", "1 kg de tomates"));

        assertThat(recette.lignes()).containsExactly(
                new LigneAssemblee(new IngredientDemande.Existant(3), "Poulet", 100),
                new LigneAssemblee(new IngredientDemande.Existant(2), "Tomate", 10));
        assertThat(recette.aVerifier()).hasSize(2).allSatisfy(remarque -> assertThat(remarque).contains("approchée"));
    }

    @Test
    void convertitApproximativementUneMasseEnVolume() {
        RecetteAssemblee recette = assembleur.assembler(recette("100 g d'huile d'olive", "1 c. à soupe d'huile d'olive"));

        // 100 g ≈ 100 ml, plus 15 ml exacts
        assertThat(recette.lignes()).containsExactly(
                new LigneAssemblee(new IngredientDemande.Existant(1), "Huile d'olive", 115));
        assertThat(recette.aVerifier()).singleElement().asString().contains("« 100 g d'huile d'olive »");
    }

    @Test
    void uneLigneSansQuantiteVautUnePieceDUnIngredientCompteALaPiece() {
        // « tomate » seule vaut 1 pincée, que la tomate du catalogue compte à la pièce : on garde le nombre
        RecetteAssemblee recette = assembleur.assembler(recette("tomate"));

        assertThat(recette.lignes()).containsExactly(
                new LigneAssemblee(new IngredientDemande.Existant(2), "Tomate", 1));
        assertThat(recette.aVerifier()).singleElement().asString().contains("approchée");
    }

    @Test
    void arronditAuDessusApresLeCumul() {
        RecetteAssemblee recette = assembleur.assembler(recette("½ tomate", "½ tomate"));

        assertThat(recette.lignes()).containsExactly(
                new LigneAssemblee(new IngredientDemande.Existant(2), "Tomate", 1));
        assertThat(recette.ingredientsSiTousExistants()).contains(Set.of(2L));
    }

    @Test
    void ignoreLesLignesIllisiblesMaisRejetteUneRecetteSansAucuneLigneLisible() {
        assertThat(assembleur.assembler(recette("2", "2 tomates")).aVerifier())
                .singleElement().asString().contains("illisible");

        assertThatThrownBy(() -> assembleur.assembler(recette("2", "-")))
                .isInstanceOf(RecetteRejeteeException.class);
    }

    private static RecetteExtraite recette(String... lignes) {
        return new RecetteExtraite("Recette test", "https://exemple.fr/recette", 4, List.of(lignes), OptionalInt.empty(),
                Optional.empty());
    }
}
