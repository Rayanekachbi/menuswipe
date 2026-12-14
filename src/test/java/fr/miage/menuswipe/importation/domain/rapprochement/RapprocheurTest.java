package fr.miage.menuswipe.importation.domain.rapprochement;

import static org.assertj.core.api.Assertions.assertThat;

import fr.miage.menuswipe.catalogue.domain.Ingredient;
import fr.miage.menuswipe.catalogue.domain.Unite;
import fr.miage.menuswipe.importation.domain.analyse.Normaliseur;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class RapprocheurTest {

    private static final Ingredient HUILE = ingredient(1, "Huile d'olive", Unite.ML);
    private static final Ingredient TOMATE = ingredient(2, "Tomate", Unite.PIECE);
    private static final Ingredient OIGNON = ingredient(3, "Oignon", Unite.PIECE);
    private static final Ingredient ECHALOTE = ingredient(4, "Échalote", Unite.PIECE);

    private final Rapprocheur rapprocheur = new Rapprocheur(List.of(HUILE, TOMATE, OIGNON, ECHALOTE));

    @Test
    void unNomNormaliseConnuEstExact() {
        Rapprochement resultat = rapprocheur.rapprocher("huile olive");

        assertThat(resultat.statut()).isEqualTo(StatutRapprochement.EXACT);
        assertThat(resultat.ingredient()).contains(HUILE);
        assertThat(resultat.similarite()).isEqualTo(1.0);
    }

    @Test
    void uneFauteDeFrappeEstRapprochee() {
        // sim(« echalotte », « echalote ») = 1 − 1/9 ≈ 0,89 ≥ 0,85
        Rapprochement resultat = rapprocheur.rapprocher("echalotte");

        assertThat(resultat.statut()).isEqualTo(StatutRapprochement.APPROCHE);
        assertThat(resultat.ingredient()).contains(ECHALOTE);
    }

    @Test
    void laTomateCeriseEtLOignonRougeSontDeNouveauxIngredients() {
        // exemples de la fiche : 1 − 7/13 ≈ 0,46 et 1 − 6/12 = 0,5
        assertThat(rapprocheur.rapprocher("tomate cerise").statut()).isEqualTo(StatutRapprochement.NOUVEAU);
        assertThat(rapprocheur.rapprocher("oignon rouge").statut()).isEqualTo(StatutRapprochement.NOUVEAU);
        assertThat(rapprocheur.rapprocher("oignon rouge").ingredient()).isEmpty();
    }

    @Test
    void leSeuilDe085EstInclus() {
        // 20 caractères : 3 différences donnent exactement 0,85, 4 en donnent 0,80
        Rapprocheur seul = new Rapprocheur(List.of(ingredient(1, "aaaaaaaaaaaaaaaaaaaa", Unite.G)));

        assertThat(seul.rapprocher("aaaaaaaaaaaaaaaaabbb").statut()).isEqualTo(StatutRapprochement.APPROCHE);
        assertThat(seul.rapprocher("aaaaaaaaaaaaaaaabbbb").statut()).isEqualTo(StatutRapprochement.NOUVEAU);
    }

    @Test
    void deuxCandidatsAEgaliteSontAVerifier() {
        Ingredient premier = ingredient(1, "aaaaaaaaab", Unite.G);
        Ingredient second = ingredient(2, "aaaaaaaaac", Unite.G);

        Rapprochement resultat = new Rapprocheur(List.of(premier, second)).rapprocher("aaaaaaaaaa");

        assertThat(resultat.statut()).isEqualTo(StatutRapprochement.A_VERIFIER);
        assertThat(resultat.ingredient()).contains(premier);
        assertThat(resultat.concurrent()).contains(second);
    }

    @Test
    void unEcartDe005NEstPlusAmbigu() {
        // 20 caractères : 0,95 et 0,90, l'écart vaut 0,05, il n'est pas « à moins de 0,05 »
        Ingredient proche = ingredient(1, "aaaaaaaaaaaaaaaaaaab", Unite.G);
        Ingredient moinsProche = ingredient(2, "aaaaaaaaaaaaaaaaaacc", Unite.G);

        Rapprochement resultat = new Rapprocheur(List.of(proche, moinsProche)).rapprocher("aaaaaaaaaaaaaaaaaaaa");

        assertThat(resultat.statut()).isEqualTo(StatutRapprochement.APPROCHE);
        assertThat(resultat.ingredient()).contains(proche);
    }

    @Test
    void deDeuxIngredientsDeMemeCleOnGardeLePlusAncien() {
        Ingredient ancien = ingredient(8, "Tomate", Unite.PIECE);
        Ingredient recent = ingredient(50, "Tomates", Unite.G);

        assertThat(new Rapprocheur(List.of(recent, ancien)).rapprocher("tomate").ingredient()).contains(ancien);
    }

    @Test
    void unIngredientCreePendantLImportEstRetrouve() {
        Ingredient sel = ingredient(99, "Sel", Unite.PINCEE);
        assertThat(rapprocheur.rapprocher("sel").statut()).isEqualTo(StatutRapprochement.NOUVEAU);

        rapprocheur.ajouter(sel);

        assertThat(rapprocheur.rapprocher("sel").ingredient()).contains(sel);
    }

    @ParameterizedTest(name = "graine {0}")
    @ValueSource(longs = {3, 14, 15, 92})
    void leStatutSuitLaMeilleureSimilariteCalculeeNaivement(long graine) {
        Random alea = new Random(graine);
        for (int essai = 0; essai < 200; essai++) {
            List<Ingredient> catalogue = new ArrayList<>();
            for (int i = 1; i <= 8; i++) {
                catalogue.add(ingredient(i, motAleatoire(alea), Unite.G));
            }
            String cle = Normaliseur.normaliser(motAleatoire(alea));
            if (cle.isEmpty()) {
                continue;
            }

            double meilleure = catalogue.stream()
                    .mapToDouble(i -> Levenshtein.similarite(cle, Normaliseur.normaliser(i.nom())))
                    .max().orElse(0);
            Rapprochement resultat = new Rapprocheur(catalogue).rapprocher(cle);

            assertThat(resultat.similarite()).isEqualTo(meilleure);
            if (meilleure == 1.0) {
                assertThat(resultat.statut()).isEqualTo(StatutRapprochement.EXACT);
            } else if (meilleure < Rapprocheur.SEUIL_SIMILARITE - 1e-9) {
                assertThat(resultat.statut()).isEqualTo(StatutRapprochement.NOUVEAU);
            } else {
                assertThat(resultat.statut()).isIn(StatutRapprochement.APPROCHE, StatutRapprochement.A_VERIFIER);
            }
        }
    }

    private static String motAleatoire(Random alea) {
        StringBuilder mot = new StringBuilder();
        int longueur = 4 + alea.nextInt(5);
        for (int i = 0; i < longueur; i++) {
            mot.append((char) ('a' + alea.nextInt(3)));
        }
        return mot.toString();
    }

    private static Ingredient ingredient(long id, String nom, Unite unite) {
        return new Ingredient(id, nom, unite, OptionalInt.empty());
    }
}
