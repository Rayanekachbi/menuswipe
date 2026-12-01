package fr.miage.menuswipe.menu.domain;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Règle de répétition : un plat apparaît au plus deux fois, et le nombre de plats répétés
 * est plafonné selon le nombre de repas k.
 *
 * <pre>
 *   k de 1 à 3   : 0 plat répété
 *   k de 4 à 7   : 1
 *   k de 8 à 12  : 2
 *   k de 13 à 14 : 3
 * </pre>
 */
public final class RegleRepetition {

    public static final int OCCURRENCES_MAX = 2;

    /** Case p : plus grand k pour lequel le plafond vaut p. */
    private static final int[] NOMBRE_REPAS_MAX_PAR_PLAFOND = {3, 7, 12, LimitesMenu.NOMBRE_REPAS_MAX};

    private RegleRepetition() {
    }

    public static int plafondPlatsRepetes(int nombreRepas) {
        LimitesMenu.verifierNombreRepas(nombreRepas);
        int plafond = 0;
        while (nombreRepas > NOMBRE_REPAS_MAX_PAR_PLAFOND[plafond]) {
            plafond++;
        }
        return plafond;
    }

    /** Vérifie la règle sur un menu complet, donné par les identifiants de ses recettes. */
    public static void verifier(List<Long> recettes) {
        Map<Long, Integer> occurrences = new HashMap<>();
        recettes.forEach(recette -> occurrences.merge(recette, 1, Integer::sum));

        int platsRepetes = 0;
        for (Map.Entry<Long, Integer> occurrence : occurrences.entrySet()) {
            if (occurrence.getValue() > OCCURRENCES_MAX) {
                throw new RegleMenuEnfreinteException("La recette " + occurrence.getKey() + " apparaît "
                        + occurrence.getValue() + " fois ; un plat apparaît au plus " + OCCURRENCES_MAX + " fois.");
            }
            if (occurrence.getValue() == OCCURRENCES_MAX) {
                platsRepetes++;
            }
        }

        int plafond = plafondPlatsRepetes(recettes.size());
        if (platsRepetes > plafond) {
            throw new RegleMenuEnfreinteException("Un menu de " + recettes.size() + " repas autorise "
                    + plafond + " plat(s) répété(s), pas " + platsRepetes + ".");
        }
    }
}
