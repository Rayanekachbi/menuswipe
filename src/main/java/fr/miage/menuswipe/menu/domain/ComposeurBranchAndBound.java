package fr.miage.menuswipe.menu.domain;

import fr.miage.menuswipe.catalogue.domain.Ingredient;
import fr.miage.menuswipe.catalogue.domain.LigneRecette;
import fr.miage.menuswipe.catalogue.domain.Recette;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Branch-and-bound de la fiche F2 (section « Branch-and-bound »).
 *
 * <ul>
 *   <li>Les candidates sont triées par utilité décroissante et choisies par rang croissant ou égal :
 *       reprendre le même rang crée un doublon, si la règle de répétition le permet. Chaque menu est ainsi
 *       visité une seule fois.</li>
 *   <li>Borne d'un menu partiel de j repas :
 *       U_choisis + (k − j) × u_max_restante − μ × restes_définitifs, où les restes définitifs sont ceux des
 *       ingrédients qu'aucune candidate encore choisissable n'utilise.</li>
 *   <li>Une branche est abandonnée si sa borne ne dépasse pas le meilleur score trouvé.</li>
 * </ul>
 *
 * <p>Pire cas : O(N(n, k) × k × m), comme la recherche exhaustive ; mémoire O(k + I).
 */
public final class ComposeurBranchAndBound implements ComposeurMenu {

    @Override
    public PropositionMenu composer(ProblemeComposition probleme) {
        List<RecetteCandidate> choisies = new Recherche(probleme).meilleursChoix();
        return PropositionMenu.evaluer(probleme.repasAventure(), choisies,
                probleme.nombrePersonnes(), probleme.penaliteRestes());
    }

    /** État d'une recherche : propre à un appel, ce qui laisse le composeur sans état et réutilisable. */
    private static final class Recherche {

        private static final int AUCUN_RANG = -1;
        private static final int SANS_FORMAT_DE_VENTE = 0;

        private final List<RecetteCandidate> candidates;
        private final int nombreCandidates;
        private final int placesLibres;
        private final int plafondRepetitions;
        private final double penaliteRestes;

        /** Les quantités sont comptées en fractions 1/denominateur pour rester exactes (voir ListeCourses). */
        private final long denominateur;
        private final int[] taillesPaquet;
        /** Rang de la dernière candidate qui utilise l'ingrédient ; AUCUN_RANG s'il n'est que dans les repas aventure. */
        private final int[] dernierUsage;
        private final int[][] ingredientsParCandidate;
        private final long[][] apportsParCandidate;

        private final long[] quantitesCumulees;
        private final int[] rangsChoisis;
        private int nombreChoisis;
        private double utiliteCourante;

        private int[] meilleursRangs;
        private double meilleurScore = Double.NEGATIVE_INFINITY;

        Recherche(ProblemeComposition probleme) {
            candidates = probleme.candidates().stream()
                    .sorted(Comparator.comparingDouble(RecetteCandidate::utilite).reversed()
                            .thenComparingLong(RecetteCandidate::id))
                    .toList();
            nombreCandidates = candidates.size();
            placesLibres = probleme.placesLibres();
            plafondRepetitions = probleme.plafondRepetitions();
            penaliteRestes = probleme.penaliteRestes();
            rangsChoisis = new int[placesLibres];

            List<Recette> toutesLesRecettes = Stream.concat(probleme.repasAventure().stream(), candidates.stream())
                    .map(RecetteCandidate::recette)
                    .toList();
            denominateur = toutesLesRecettes.stream().mapToLong(Recette::portions).reduce(1, Arithmetique::ppcm);

            Map<Long, Integer> indexIngredients = indexerIngredients(toutesLesRecettes);
            taillesPaquet = new int[indexIngredients.size()];
            dernierUsage = new int[indexIngredients.size()];
            quantitesCumulees = new long[indexIngredients.size()];
            Arrays.fill(dernierUsage, AUCUN_RANG);
            for (Recette recette : toutesLesRecettes) {
                for (LigneRecette ligne : recette.lignes()) {
                    Ingredient ingredient = ligne.ingredient();
                    taillesPaquet[indexIngredients.get(ingredient.id())] =
                            ingredient.taillePaquet().orElse(SANS_FORMAT_DE_VENTE);
                }
            }

            ingredientsParCandidate = new int[nombreCandidates][];
            apportsParCandidate = new long[nombreCandidates][];
            int nombrePersonnes = probleme.nombrePersonnes();
            for (int rang = 0; rang < nombreCandidates; rang++) {
                Recette recette = candidates.get(rang).recette();
                ingredientsParCandidate[rang] = indices(recette, indexIngredients);
                apportsParCandidate[rang] = apports(recette, nombrePersonnes);
                for (int ingredient : ingredientsParCandidate[rang]) {
                    dernierUsage[ingredient] = rang; // rangs croissants : la dernière affectation est le maximum
                }
            }

            for (RecetteCandidate aventure : probleme.repasAventure()) {
                int[] ingredients = indices(aventure.recette(), indexIngredients);
                long[] apports = apports(aventure.recette(), nombrePersonnes);
                for (int i = 0; i < ingredients.length; i++) {
                    quantitesCumulees[ingredients[i]] += apports[i];
                }
                utiliteCourante += aventure.utilite();
            }
        }

        List<RecetteCandidate> meilleursChoix() {
            if (placesLibres == 0) {
                return List.of();
            }
            explorer(0, AUCUN_RANG, 0);
            return Arrays.stream(meilleursRangs).mapToObj(candidates::get).toList();
        }

        private void explorer(int depart, int dernierRang, int repetes) {
            for (int rang = depart; rang < nombreCandidates; rang++) {
                boolean doublon = rang == dernierRang;
                if (doublon && repetes == plafondRepetitions) {
                    continue;
                }
                ajouter(rang);
                int nouveauxRepetes = doublon ? repetes + 1 : repetes;
                // après un doublon, on passe au rang suivant : un plat apparaît au plus deux fois
                int prochainDepart = doublon ? rang + 1 : rang;
                if (nombreChoisis == placesLibres) {
                    evaluerMenuComplet();
                } else if (borne(prochainDepart, rang, nouveauxRepetes) > meilleurScore) {
                    explorer(prochainDepart, rang, nouveauxRepetes);
                }
                retirer(rang);
            }
        }

        private double borne(int depart, int dernierRang, int repetes) {
            int premier = depart;
            if (premier == dernierRang && repetes == plafondRepetitions) {
                premier++;
            }
            if (premier >= nombreCandidates) {
                return Double.NEGATIVE_INFINITY; // des places restent, mais plus aucune candidate
            }
            double utiliteMaxRestante = candidates.get(premier).utilite(); // triées : c'est la meilleure restante
            int placesRestantes = placesLibres - nombreChoisis;
            return utiliteCourante + placesRestantes * utiliteMaxRestante
                    - penaliteRestes * restesDefinitifs(premier);
        }

        /** Restes des ingrédients que plus aucune candidate de rang ≥ premier n'utilisera. */
        private double restesDefinitifs(int premier) {
            double restes = 0;
            for (int ingredient = 0; ingredient < quantitesCumulees.length; ingredient++) {
                if (dernierUsage[ingredient] < premier) {
                    restes += fractionRestante(ingredient);
                }
            }
            return restes;
        }

        private void evaluerMenuComplet() {
            double restes = 0;
            for (int ingredient = 0; ingredient < quantitesCumulees.length; ingredient++) {
                restes += fractionRestante(ingredient);
            }
            double score = utiliteCourante - penaliteRestes * restes;
            if (score > meilleurScore) {
                meilleurScore = score;
                meilleursRangs = Arrays.copyOf(rangsChoisis, nombreChoisis);
            }
        }

        private double fractionRestante(int ingredient) {
            long quantite = quantitesCumulees[ingredient];
            if (quantite == 0 || taillesPaquet[ingredient] == SANS_FORMAT_DE_VENTE) {
                return 0;
            }
            return Paquets.fractionRestante(Math.ceilDiv(quantite, denominateur), taillesPaquet[ingredient]);
        }

        private void ajouter(int rang) {
            rangsChoisis[nombreChoisis++] = rang;
            utiliteCourante += candidates.get(rang).utilite();
            modifierQuantites(rang, 1);
        }

        private void retirer(int rang) {
            nombreChoisis--;
            utiliteCourante -= candidates.get(rang).utilite();
            modifierQuantites(rang, -1);
        }

        private void modifierQuantites(int rang, int sens) {
            int[] ingredients = ingredientsParCandidate[rang];
            long[] apports = apportsParCandidate[rang];
            for (int i = 0; i < ingredients.length; i++) {
                quantitesCumulees[ingredients[i]] += sens * apports[i];
            }
        }

        private long[] apports(Recette recette, int nombrePersonnes) {
            long facteur = Math.multiplyExact(nombrePersonnes, denominateur / recette.portions());
            return recette.lignes().stream()
                    .mapToLong(ligne -> Math.multiplyExact(ligne.quantite(), facteur))
                    .toArray();
        }

        private static int[] indices(Recette recette, Map<Long, Integer> indexIngredients) {
            return recette.lignes().stream()
                    .mapToInt(ligne -> indexIngredients.get(ligne.ingredient().id()))
                    .toArray();
        }

        private static Map<Long, Integer> indexerIngredients(List<Recette> recettes) {
            Map<Long, Integer> index = new HashMap<>();
            recettes.forEach(recette -> recette.lignes()
                    .forEach(ligne -> index.putIfAbsent(ligne.ingredient().id(), index.size())));
            return index;
        }
    }
}
