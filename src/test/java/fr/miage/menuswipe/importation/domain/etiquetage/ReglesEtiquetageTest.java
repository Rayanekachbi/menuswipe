package fr.miage.menuswipe.importation.domain.etiquetage;

import static fr.miage.menuswipe.importation.domain.etiquetage.ReglesEtiquetage.ABORDABLE;
import static fr.miage.menuswipe.importation.domain.etiquetage.ReglesEtiquetage.CHER;
import static fr.miage.menuswipe.importation.domain.etiquetage.ReglesEtiquetage.EQUILIBRE;
import static fr.miage.menuswipe.importation.domain.etiquetage.ReglesEtiquetage.GOURMAND;
import static fr.miage.menuswipe.importation.domain.etiquetage.ReglesEtiquetage.HEALTHY;
import static fr.miage.menuswipe.importation.domain.etiquetage.ReglesEtiquetage.MOYEN;
import static org.assertj.core.api.Assertions.assertThat;

import fr.miage.menuswipe.catalogue.domain.Etiquettes;
import fr.miage.menuswipe.importation.domain.analyse.Normaliseur;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ReglesEtiquetageTest {

    private static final long GRAINE = 20_261_208L;
    private static final int RECETTES_ALEATOIRES = 500;
    private static final int INGREDIENTS_MAX = 20;
    private static final List<String> LEGUMES = List.of("Carotte", "Courgette", "Poivron", "Tomate", "Oignon",
            "Aubergine", "Poireau", "Navet", "Céleri", "Brocoli", "Épinards", "Lentilles", "Pois chiches",
            "Fenouil");
    private static final List<String> ASSAISONNEMENTS = List.of("Sel", "Poivre", "Thym", "Laurier", "Cumin");
    // ingrédients réels des recettes importées : légumes, féculents, viandes, poissons, gras, luxe, épices
    private static final List<String> RESERVE = List.of("Oignon", "Huile d'olive", "Ail", "Beurre", "Œuf",
            "Parmesan", "Farine", "Carotte", "Vin blanc", "Crème liquide", "Lait", "Tomate", "Pomme de terre",
            "Échalotes", "Thym séché", "Persil", "Courgette", "Champignons de Paris", "Gruyère", "Lardons",
            "Bœuf haché", "Citron", "Riz", "Poulet", "Saumon", "Crevettes décortiquées", "Lentilles",
            "Pois chiches", "Épinards", "Poivron rouge", "Aubergine", "Noix de Saint-Jacques", "Magret de canard",
            "Jambon", "Chorizo", "Mozzarella", "Sel", "Poivre", "Cumin", "Bouillon de volaille", "Tofu",
            "Steak végétal", "Pâtes", "Morilles", "Cabillaud", "Patate douce", "Coriandre", "Lait de coco",
            "Fond de veau");

    // --- prix -------------------------------------------------------------------------------------------------

    @ParameterizedTest(name = "{0} → prix {2}")
    @CsvSource(delimiter = '|', quoteCharacter = '"', textBlock = """
            Ratatouille                  | Aubergine;Courgette;Poivron;Tomate;Oignon;Ail;Huile d'olive | 1
            Soupe de légumes             | Bouillon de bœuf;Carotte;Poireau;Pomme de terre             | 1
            Burger végétarien            | Pain;Steak végétal;Cheddar;Salade                           | 1
            Poulet basquaise             | Poulet;Poivron;Tomate;Oignon;Sel                            | 2
            Bœuf bourguignon             | Bœuf;Carotte;Oignon;Vin rouge;Lardons                       | 2
            Moules marinières            | Moules;Échalote;Vin blanc;Persil                            | 2
            Risotto aux truffes          | Riz;Truffe;Parmesan;Bouillon de légumes                     | 3
            Saint-Jacques à la bretonne  | Noix de Saint-Jacques;Beurre;Persil                         | 3
            Coquilles du chef            | Pâtes;Crème;Échalote                                        | 1
            Coquilles Saint-Jacques      | Pâtes;Crème;Échalote                                        | 3
            """)
    void prixSelonLaViandeLePoissonEtLeLuxe(String nom, String ingredients, int prix) {
        assertThat(ReglesEtiquetage.etiqueter(recette(nom, ingredients)).niveauPrix()).hasValue(prix);
    }

    @Test
    void auDelaDeDouzeIngredientsPrincipauxUnPlatDeViandeOuDePoissonEstCher() {
        List<String> douze = new ArrayList<>(List.of("Bœuf"));
        douze.addAll(LEGUMES.subList(0, ReglesEtiquetage.PRINCIPAUX_CHER - 1));
        List<String> treize = new ArrayList<>(douze);
        treize.add(LEGUMES.get(ReglesEtiquetage.PRINCIPAUX_CHER - 1));

        assertThat(niveauPrix("Mijoté", douze)).isEqualTo(MOYEN);
        assertThat(niveauPrix("Mijoté", treize)).isEqualTo(CHER);
        assertThat(niveauPrix("Mijoté", sansViande(treize))).as("végétarien : le nombre ne compte pas")
                .isEqualTo(ABORDABLE);
    }

    @Test
    void lesAssaisonnementsNeComptentPasParmiLesIngredientsPrincipaux() {
        List<String> douze = new ArrayList<>(List.of("Bœuf"));
        douze.addAll(LEGUMES.subList(0, ReglesEtiquetage.PRINCIPAUX_CHER - 1));
        douze.addAll(ASSAISONNEMENTS);

        assertThat(ReglesEtiquetage.profil(new RecetteAEtiqueter("Mijoté", douze)).principaux())
                .isEqualTo(ReglesEtiquetage.PRINCIPAUX_CHER);
        assertThat(niveauPrix("Mijoté", douze)).isEqualTo(MOYEN);
    }

    // --- santé ------------------------------------------------------------------------------------------------

    @ParameterizedTest(name = "{0} → santé {2}")
    @CsvSource(delimiter = '|', quoteCharacter = '"', textBlock = """
            Pâtes carbonara      | Pâtes;Lardons;Crème fraîche;Parmesan;Poivre                                | 1
            Pâtes à la crème     | Pâtes;Crème fraîche;Parmesan;Poivre                                        | 2
            Pizza margherita     | Pâte à pizza;Tomate;Basilic                                                | 1
            Gratin de courgettes | Courgette;Œuf;Lait                                                         | 1
            Saumon aux légumes   | Saumon;Carotte;Courgette;Poireau;Brocoli;Fenouil;Citron;Sel                | 3
            Dahl de lentilles    | Lentilles corail;Tomate;Oignon;Carotte;Épinards;Lait de coco;Riz;Curry     | 3
            Bœuf aux légumes     | Bœuf;Carotte;Courgette;Poireau;Brocoli;Fenouil;Citron;Sel                  | 2
            Saumon au beurre     | Saumon;Carotte;Courgette;Poireau;Brocoli;Fenouil;Beurre;Crème;Gruyère      | 1
            Salade composée      | Tomate;Concombre;Maïs;Œuf;Sel                                              | 2
            """)
    void santeSelonLeGrasLeNomLaVarieteEtLaViande(String nom, String ingredients, int sante) {
        assertThat(ReglesEtiquetage.etiqueter(recette(nom, ingredients)).niveauHealthy()).hasValue(sante);
    }

    @Test
    void ilFautAssezDIngredientsPrincipauxPourEtreHealthy() {
        List<String> sousLeSeuil = new ArrayList<>(List.of("Cabillaud"));
        sousLeSeuil.addAll(LEGUMES.subList(0, ReglesEtiquetage.VARIETE_MIN - 2));
        List<String> auSeuil = new ArrayList<>(sousLeSeuil);
        auSeuil.add(LEGUMES.get(ReglesEtiquetage.VARIETE_MIN - 2));

        assertThat(niveauSante("Poisson", sousLeSeuil)).isEqualTo(EQUILIBRE);
        assertThat(niveauSante("Poisson", auSeuil)).isEqualTo(HEALTHY);
    }

    @Test
    void lesIngredientsGrasNeRendentPasUnPlatPlusVarie() {
        List<String> legumesEtFromage = new ArrayList<>(LEGUMES.subList(0, ReglesEtiquetage.VARIETE_MIN - 1));
        legumesEtFromage.add("Mozzarella");

        assertThat(ReglesEtiquetage.profil(new RecetteAEtiqueter("Salade", legumesEtFromage)).variete())
                .isEqualTo(ReglesEtiquetage.VARIETE_MIN - 1);
        assertThat(niveauSante("Salade", legumesEtFromage)).isEqualTo(EQUILIBRE);
    }

    @Test
    void uneRecetteSansIngredientReconnuEstAbordableEtEquilibree() {
        assertThat(ReglesEtiquetage.etiqueter(new RecetteAEtiqueter("Mystère", List.of("Quinoa"))))
                .isEqualTo(new Etiquettes(OptionalInt.of(ABORDABLE), OptionalInt.of(EQUILIBRE),
                        Optional.of(ReglesEtiquetage.MODELE)));
    }

    @Test
    void ilFautTroisIngredientsGrasPourEtreGourmand() {
        assertThat(niveauSante("Pâtes", List.of("Pâtes", "Beurre", "Parmesan"))).isEqualTo(EQUILIBRE);
        assertThat(niveauSante("Pâtes", List.of("Pâtes", "Beurre", "Parmesan", "Crème"))).isEqualTo(GOURMAND);
    }

    // --- invariants et propriétés -------------------------------------------------------------------------------

    @Test
    void lesDeuxNiveauxSontToujoursConnusEtSignesParLesRegles() {
        Random hasard = new Random(GRAINE);
        for (int i = 0; i < RECETTES_ALEATOIRES; i++) {
            Etiquettes etiquettes = ReglesEtiquetage.etiqueter(new RecetteAEtiqueter("Recette " + i, tirer(hasard)));

            assertThat(etiquettes.niveauPrix()).isPresent();
            assertThat(etiquettes.niveauHealthy()).isPresent();
            assertThat(etiquettes.modele()).contains(ReglesEtiquetage.MODELE);
        }
    }

    @Test
    void lOrdreDesIngredientsNeChangeRien() {
        Random hasard = new Random(GRAINE);
        for (int i = 0; i < RECETTES_ALEATOIRES; i++) {
            List<String> ingredients = tirer(hasard);
            List<String> melanges = new ArrayList<>(ingredients);
            Collections.shuffle(melanges, hasard);

            assertThat(etiqueter(melanges)).isEqualTo(etiqueter(ingredients));
        }
    }

    @Test
    void ajouterDesAssaisonnementsNeChangeAucunNiveau() {
        Random hasard = new Random(GRAINE);
        for (int i = 0; i < RECETTES_ALEATOIRES; i++) {
            List<String> ingredients = tirer(hasard);
            List<String> assaisonnes = new ArrayList<>(ingredients);
            assaisonnes.addAll(ASSAISONNEMENTS);

            assertThat(etiqueter(assaisonnes)).isEqualTo(etiqueter(ingredients));
        }
    }

    @Test
    void unProduitDeLuxeRendToujoursLaRecetteChere() {
        Random hasard = new Random(GRAINE);
        for (int i = 0; i < RECETTES_ALEATOIRES; i++) {
            List<String> ingredients = tirer(hasard);
            ingredients.add("Truffe noire");

            assertThat(niveauPrix("Recette", ingredients)).isEqualTo(CHER);
        }
    }

    @Test
    void sansViandePoissonNiLuxeUneRecetteEstAbordable() {
        Random hasard = new Random(GRAINE);
        for (int i = 0; i < RECETTES_ALEATOIRES; i++) {
            assertThat(niveauPrix("Recette", sansViande(tirer(hasard)))).isEqualTo(ABORDABLE);
        }
    }

    @Test
    void ajouterUnIngredientGrasNeRendJamaisUneRecettePlusSaine() {
        Random hasard = new Random(GRAINE);
        for (int i = 0; i < RECETTES_ALEATOIRES; i++) {
            List<String> ingredients = tirer(hasard);
            List<String> plusGras = new ArrayList<>(ingredients);
            plusGras.add("Mascarpone");

            assertThat(niveauSante("Recette", plusGras)).isLessThanOrEqualTo(niveauSante("Recette", ingredients));
        }
    }

    // --- outils -----------------------------------------------------------------------------------------------

    private static RecetteAEtiqueter recette(String nom, String ingredients) {
        return new RecetteAEtiqueter(nom, Arrays.asList(ingredients.split(";")));
    }

    private static Etiquettes etiqueter(List<String> ingredients) {
        return ReglesEtiquetage.etiqueter(new RecetteAEtiqueter("Recette", ingredients));
    }

    private static int niveauPrix(String nom, List<String> ingredients) {
        return ReglesEtiquetage.etiqueter(new RecetteAEtiqueter(nom, ingredients)).niveauPrix().orElseThrow();
    }

    private static int niveauSante(String nom, List<String> ingredients) {
        return ReglesEtiquetage.etiqueter(new RecetteAEtiqueter(nom, ingredients)).niveauHealthy().orElseThrow();
    }

    /** Recette tirée au hasard dans la réserve : de 1 à {@value #INGREDIENTS_MAX} ingrédients distincts. */
    private static List<String> tirer(Random hasard) {
        List<String> melange = new ArrayList<>(RESERVE);
        Collections.shuffle(melange, hasard);
        return new ArrayList<>(melange.subList(0, 1 + hasard.nextInt(INGREDIENTS_MAX)));
    }

    private static List<String> sansViande(List<String> ingredients) {
        return ingredients.stream().filter(nom -> !animalOuLuxe(Normaliseur.simplifier(nom))).toList();
    }

    private static boolean animalOuLuxe(String simplifie) {
        return VocabulaireCuisine.VIANDE.reconnait(simplifie)
                || VocabulaireCuisine.POISSON_OU_VOLAILLE.reconnait(simplifie)
                || VocabulaireCuisine.LUXE.reconnait(simplifie);
    }
}
