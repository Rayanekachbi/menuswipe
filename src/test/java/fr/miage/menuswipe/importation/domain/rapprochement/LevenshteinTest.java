package fr.miage.menuswipe.importation.domain.rapprochement;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class LevenshteinTest {

    private static final String ALPHABET = "abc ";
    private static final int TIRAGES = 300;

    @ParameterizedTest(name = "d({0}, {1}) = {2}")
    @CsvSource(value = {
            "kitten, sitting, 3",
            "'', abc, 3",
            "abc, '', 3",
            "'', '', 0",
            "tomate, tomate, 0",
            "oignon rouge, oignon, 6",
            "tomate cerise, tomate, 7",
            "echalotte, echalote, 1"
    })
    void distancesConnues(String a, String b, int attendue) {
        assertThat(Levenshtein.distance(a, b)).isEqualTo(attendue);
    }

    @Test
    void similariteDesExemplesDeLaFiche() {
        assertThat(Levenshtein.similarite("oignon rouge", "oignon")).isEqualTo(0.5);
        assertThat(Levenshtein.similarite("tomate cerise", "tomate")).isCloseTo(1 - 7.0 / 13, within());
        assertThat(Levenshtein.similarite("", "")).isEqualTo(1.0);
    }

    @ParameterizedTest(name = "graine {0}")
    @ValueSource(longs = {1, 7, 42, 2026})
    void egaleLaDefinitionRecursiveSurDePetitesChaines(long graine) {
        Random alea = new Random(graine);
        for (int i = 0; i < TIRAGES; i++) {
            String a = chaine(alea, 6);
            String b = chaine(alea, 6);
            assertThat(Levenshtein.distance(a, b)).as("d(%s, %s)", a, b).isEqualTo(naive(a, b));
        }
    }

    @ParameterizedTest(name = "graine {0}")
    @ValueSource(longs = {1, 7, 42, 2026})
    void estUneDistance(long graine) {
        Random alea = new Random(graine);
        for (int i = 0; i < TIRAGES; i++) {
            String a = chaine(alea, 12);
            String b = chaine(alea, 12);
            String c = chaine(alea, 12);
            int ab = Levenshtein.distance(a, b);
            assertThat(Levenshtein.distance(a, a)).isZero();
            assertThat(Levenshtein.distance(b, a)).isEqualTo(ab);
            assertThat(ab).isBetween(Math.abs(a.length() - b.length()), Math.max(a.length(), b.length()));
            assertThat(ab).isLessThanOrEqualTo(Levenshtein.distance(a, c) + Levenshtein.distance(c, b));
            assertThat(Levenshtein.similarite(a, b)).isBetween(0.0, 1.0);
        }
    }

    /** Définition directe, exponentielle : la référence sur des chaînes courtes. */
    private static int naive(String a, String b) {
        if (a.isEmpty()) {
            return b.length();
        }
        if (b.isEmpty()) {
            return a.length();
        }
        int substitution = a.charAt(0) == b.charAt(0) ? 0 : 1;
        return Math.min(Math.min(
                        naive(a.substring(1), b) + 1,
                        naive(a, b.substring(1)) + 1),
                naive(a.substring(1), b.substring(1)) + substitution);
    }

    private static String chaine(Random alea, int longueurMax) {
        StringBuilder texte = new StringBuilder();
        int longueur = alea.nextInt(longueurMax + 1);
        for (int i = 0; i < longueur; i++) {
            texte.append(ALPHABET.charAt(alea.nextInt(ALPHABET.length())));
        }
        return texte.toString();
    }

    private static org.assertj.core.data.Offset<Double> within() {
        return org.assertj.core.data.Offset.offset(1e-12);
    }
}
