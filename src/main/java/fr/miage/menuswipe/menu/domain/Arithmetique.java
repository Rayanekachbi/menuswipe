package fr.miage.menuswipe.menu.domain;

/** Calculs entiers exacts : les débordements lèvent une exception au lieu de fausser les quantités. */
final class Arithmetique {

    private Arithmetique() {
    }

    static long ppcm(long a, long b) {
        return Math.multiplyExact(a / pgcd(a, b), b);
    }

    /** Algorithme d'Euclide. */
    private static long pgcd(long a, long b) {
        long x = a;
        long y = b;
        while (y != 0) {
            long reste = x % y;
            x = y;
            y = reste;
        }
        return x;
    }
}
