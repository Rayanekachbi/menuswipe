package fr.miage.menuswipe.menu.domain;

import fr.miage.menuswipe.catalogue.domain.Ingredient;
import java.util.Objects;
import java.util.OptionalLong;

/**
 * Ce qu'il faut acheter d'un ingrédient pour tout le menu.
 *
 * @param quantite quantité totale nécessaire, dans l'unité de l'ingrédient, arrondie à l'entier supérieur
 */
public record LigneCourses(Ingredient ingredient, long quantite) {

    public LigneCourses {
        Objects.requireNonNull(ingredient, "L'ingrédient est obligatoire.");
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité à acheter doit être strictement positive.");
        }
    }

    /** La quantité à lire dans la liste : en grammes ou en millilitres plutôt qu'en dizaines de cuillères. */
    public QuantiteLisible quantiteLisible() {
        return ConversionCourses.lisible(ingredient, quantite);
    }

    /** Nombre de paquets à acheter ; absent si l'ingrédient s'achète à la quantité exacte. */
    public OptionalLong nombrePaquets() {
        return ingredient.taillePaquet().isPresent()
                ? OptionalLong.of(Paquets.nombrePaquets(quantite, ingredient.taillePaquet().getAsInt()))
                : OptionalLong.empty();
    }

    /** Quantité achetée mais non utilisée ; 0 sans format de vente. */
    public long reste() {
        return ingredient.taillePaquet().isPresent()
                ? Paquets.reste(quantite, ingredient.taillePaquet().getAsInt())
                : 0;
    }

    /** Fraction du dernier paquet non utilisée, dans [0 ; 1[ ; 0 sans format de vente. */
    public double fractionRestante() {
        return ingredient.taillePaquet().isPresent()
                ? Paquets.fractionRestante(quantite, ingredient.taillePaquet().getAsInt())
                : 0;
    }
}
