package fr.miage.menuswipe.importation.domain.assemblage;

import fr.miage.menuswipe.catalogue.domain.Ingredient;
import fr.miage.menuswipe.catalogue.domain.IngredientDemande;
import fr.miage.menuswipe.catalogue.domain.Unite;
import fr.miage.menuswipe.importation.domain.RecetteExtraite;
import fr.miage.menuswipe.importation.domain.RecetteRejeteeException;
import fr.miage.menuswipe.importation.domain.analyse.AnalyseurLigne;
import fr.miage.menuswipe.importation.domain.analyse.ConversionUnites;
import fr.miage.menuswipe.importation.domain.analyse.LigneAnalysee;
import fr.miage.menuswipe.importation.domain.rapprochement.Rapprochement;
import fr.miage.menuswipe.importation.domain.rapprochement.Rapprocheur;
import fr.miage.menuswipe.importation.domain.rapprochement.StatutRapprochement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Transforme les lignes brutes d'une recette en lignes du catalogue (F4, étapes 3 à 5 de l'algorithme).
 *
 * <p>Chaque ligne est analysée, rapprochée du catalogue, puis convertie dans l'unité de l'ingrédient
 * retenu. Deux lignes du même ingrédient (« sel » pour la pâte et pour la sauce) sont additionnées :
 * le catalogue n'accepte qu'une ligne par ingrédient. Les quantités sont arrondies à l'entier supérieur
 * à la fin seulement, pour ne pas cumuler les arrondis.
 */
public final class AssembleurRecette {

    private final Rapprocheur rapprocheur;

    public AssembleurRecette(Rapprocheur rapprocheur) {
        this.rapprocheur = Objects.requireNonNull(rapprocheur);
    }

    /** @throws RecetteRejeteeException si aucune ligne n'est lisible */
    public RecetteAssemblee assembler(RecetteExtraite recette) {
        Map<Long, Cumul> existants = new LinkedHashMap<>();
        Map<String, Cumul> nouveaux = new LinkedHashMap<>();
        List<String> aVerifier = new ArrayList<>();

        for (String brute : recette.lignes()) {
            Optional<LigneAnalysee> analysee = AnalyseurLigne.analyser(brute);
            if (analysee.isEmpty()) {
                aVerifier.add("ligne illisible, ignorée : « " + brute + " »");
                continue;
            }
            LigneAnalysee ligne = analysee.get();
            Rapprochement rapprochement = rapprocheur.rapprocher(ligne.cle());
            if (rapprochement.statut() == StatutRapprochement.A_VERIFIER) {
                aVerifier.add(decrireAmbiguite(ligne, rapprochement));
            }
            Optional<Ingredient> retenu = rapprochement.ingredient();
            if (retenu.isPresent()) {
                Ingredient ingredient = retenu.get();
                existants.computeIfAbsent(ingredient.id(),
                                id -> new Cumul(new IngredientDemande.Existant(id), ingredient.nom(), ingredient.unite()))
                        .ajouter(ligne, aVerifier);
            } else {
                nouveaux.computeIfAbsent(ligne.cle(),
                                cle -> new Cumul(new IngredientDemande.Nouveau(ligne.nomAffiche(), ligne.unite()),
                                        ligne.nomAffiche(), ligne.unite()))
                        .ajouter(ligne, aVerifier);
            }
        }

        List<LigneAssemblee> lignes = new ArrayList<>();
        existants.values().forEach(cumul -> lignes.add(cumul.versLigne()));
        nouveaux.values().forEach(cumul -> lignes.add(cumul.versLigne()));
        if (lignes.isEmpty()) {
            throw new RecetteRejeteeException("aucune ligne d'ingrédient lisible");
        }
        return new RecetteAssemblee(recette, lignes, aVerifier);
    }

    private static String decrireAmbiguite(LigneAnalysee ligne, Rapprochement rapprochement) {
        return String.format(Locale.FRANCE, "« %s » rapprochée de « %s » (similarité %.2f), concurrent « %s »",
                ligne.ligneBrute(),
                rapprochement.ingredient().map(Ingredient::nom).orElse("?"),
                rapprochement.similarite(),
                rapprochement.concurrent().map(Ingredient::nom).orElse("?"));
    }

    /** Quantité cumulée d'un ingrédient, dans son unité. */
    private static final class Cumul {

        private final IngredientDemande ingredient;
        private final String nom;
        private final Unite unite;
        private double quantite;

        Cumul(IngredientDemande ingredient, String nom, Unite unite) {
            this.ingredient = ingredient;
            this.nom = nom;
            this.unite = unite;
        }

        void ajouter(LigneAnalysee ligne, List<String> aVerifier) {
            ConversionUnites.Conversion conversion = ConversionUnites.convertir(ligne.quantite(), ligne.unite(), unite);
            quantite += conversion.quantite();
            if (conversion.approchee()) {
                aVerifier.add(String.format(Locale.FRANCE, "« %s » : %s converti en %s par équivalence approchée"
                        + " (« %s », %.1f)", ligne.ligneBrute(), ligne.unite(), unite, nom, conversion.quantite()));
            }
        }

        LigneAssemblee versLigne() {
            return new LigneAssemblee(ingredient, nom, ConversionUnites.arrondirAuDessus(quantite));
        }
    }
}
