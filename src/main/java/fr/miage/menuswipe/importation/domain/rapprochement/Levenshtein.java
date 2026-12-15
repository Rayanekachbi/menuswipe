package fr.miage.menuswipe.importation.domain.rapprochement;

import java.util.Objects;

/**
 * Distance d'édition de Levenshtein : nombre minimal d'insertions, de suppressions et de substitutions
 * d'un caractère pour passer d'une chaîne à l'autre.
 *
 * <p>Programmation dynamique ligne par ligne : D[i][j] = min(D[i-1][j] + 1, D[i][j-1] + 1,
 * D[i-1][j-1] + (a[i] ≠ b[j])). Seules deux lignes sont gardées : O(|a|·|b|) en temps,
 * O(min(|a|, |b|)) en mémoire.
 */
public final class Levenshtein {

    private Levenshtein() {
    }

    public static int distance(String a, String b) {
        Objects.requireNonNull(a);
        Objects.requireNonNull(b);
        // la ligne gardée en mémoire porte sur la chaîne la plus courte
        boolean aEstLaPlusLongue = a.length() >= b.length();
        String longue = aEstLaPlusLongue ? a : b;
        String courte = aEstLaPlusLongue ? b : a;

        int[] precedente = new int[courte.length() + 1];
        int[] courante = new int[courte.length() + 1];
        for (int j = 0; j <= courte.length(); j++) {
            precedente[j] = j;
        }
        for (int i = 1; i <= longue.length(); i++) {
            courante[0] = i;
            for (int j = 1; j <= courte.length(); j++) {
                int substitution = longue.charAt(i - 1) == courte.charAt(j - 1) ? 0 : 1;
                courante[j] = Math.min(
                        Math.min(precedente[j] + 1, courante[j - 1] + 1),
                        precedente[j - 1] + substitution);
            }
            int[] echange = precedente;
            precedente = courante;
            courante = echange;
        }
        return precedente[courte.length()];
    }

    /** {@code 1 − distance / longueur de la plus longue}, dans [0 ; 1] ; 1 pour deux chaînes vides. */
    public static double similarite(String a, String b) {
        int longueur = Math.max(a.length(), b.length());
        return longueur == 0 ? 1.0 : 1.0 - (double) distance(a, b) / longueur;
    }
}
