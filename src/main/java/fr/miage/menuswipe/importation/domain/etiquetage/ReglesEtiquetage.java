package fr.miage.menuswipe.importation.domain.etiquetage;

import static fr.miage.menuswipe.importation.domain.etiquetage.VocabulaireCuisine.ASSAISONNEMENT;
import static fr.miage.menuswipe.importation.domain.etiquetage.VocabulaireCuisine.GRAS;
import static fr.miage.menuswipe.importation.domain.etiquetage.VocabulaireCuisine.LUXE;
import static fr.miage.menuswipe.importation.domain.etiquetage.VocabulaireCuisine.PLAT_GOURMAND;
import static fr.miage.menuswipe.importation.domain.etiquetage.VocabulaireCuisine.POISSON_OU_VOLAILLE;
import static fr.miage.menuswipe.importation.domain.etiquetage.VocabulaireCuisine.VIANDE;

import fr.miage.menuswipe.catalogue.domain.Etiquettes;
import fr.miage.menuswipe.importation.domain.analyse.Normaliseur;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * Étiquetage par règles sur les ingrédients (F4) : la stratégie par défaut, Laya restant branchable.
 *
 * <p>En deux temps : les listes fermées de {@link VocabulaireCuisine} décrivent la recette ({@link ProfilRecette}),
 * puis deux arbres de décision donnent les niveaux, toujours connus.
 * <ul>
 *   <li>Prix : $$$ pour un produit de luxe, ou pour de la viande ou du poisson avec plus de
 *       {@value #PRINCIPAUX_CHER} ingrédients principaux ; $$ pour de la viande, du poisson ou de la volaille ;
 *       $ pour un plat végétarien.</li>
 *   <li>Santé : gourmand pour au moins {@value #GRAS_MIN} ingrédients gras ou un nom de plat riche ou de
 *       restauration rapide ; healthy pour au moins {@value #VARIETE_MIN} ingrédients principaux non gras,
 *       sans viande rouge ni charcuterie (poisson, volaille ou végétarien) ; équilibré sinon.</li>
 * </ul>
 * Un ingrédient principal n'est pas un assaisonnement (sel, poivre, herbes, épices, ail, huile, beurre…). Un
 * ingrédient gras ne compte pas dans la variété : ajouter du fromage ne rend jamais un plat plus sain.
 *
 * <p>Complexité : O(n × L) pour n ingrédients et L mots-clés au total.
 */
public final class ReglesEtiquetage {

    /** Nom enregistré avec les étiquettes, à la place du nom d'un modèle. */
    public static final String MODELE = "regles-ingredients";

    static final int PRINCIPAUX_CHER = 12;
    static final int VARIETE_MIN = 6;
    static final int GRAS_MIN = 3;

    static final int ABORDABLE = 1;
    static final int MOYEN = 2;
    static final int CHER = 3;
    static final int GOURMAND = 1;
    static final int EQUILIBRE = 2;
    static final int HEALTHY = 3;

    private ReglesEtiquetage() {
    }

    public static Etiquettes etiqueter(RecetteAEtiqueter recette) {
        ProfilRecette profil = profil(recette);
        return new Etiquettes(OptionalInt.of(niveauPrix(profil)), OptionalInt.of(niveauSante(profil)),
                Optional.of(MODELE));
    }

    static ProfilRecette profil(RecetteAEtiqueter recette) {
        String nom = Normaliseur.simplifier(recette.nom());
        List<String> ingredients = recette.ingredients().stream().map(Normaliseur::simplifier).toList();
        List<String> principaux = ingredients.stream().filter(ingredient -> !ASSAISONNEMENT.reconnait(ingredient))
                .toList();
        return new ProfilRecette(
                compter(ingredients, VIANDE) > 0,
                compter(ingredients, POISSON_OU_VOLAILLE) > 0,
                compter(ingredients, LUXE) > 0 || LUXE.reconnait(nom),
                compter(ingredients, GRAS),
                PLAT_GOURMAND.reconnait(nom),
                principaux.size(),
                principaux.size() - compter(principaux, GRAS));
    }

    static int niveauPrix(ProfilRecette profil) {
        if (profil.luxe() || profil.produitAnimal() && profil.principaux() > PRINCIPAUX_CHER) {
            return CHER;
        }
        return profil.produitAnimal() ? MOYEN : ABORDABLE;
    }

    static int niveauSante(ProfilRecette profil) {
        if (profil.ingredientsGras() >= GRAS_MIN || profil.platGourmand()) {
            return GOURMAND;
        }
        return !profil.viande() && profil.variete() >= VARIETE_MIN ? HEALTHY : EQUILIBRE;
    }

    private static int compter(List<String> ingredients, FamilleIngredients famille) {
        return (int) ingredients.stream().filter(famille::reconnait).count();
    }
}
