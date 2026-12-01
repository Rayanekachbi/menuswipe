package fr.miage.menuswipe.menu.domain;

import fr.miage.menuswipe.catalogue.domain.Ingredient;
import fr.miage.menuswipe.catalogue.domain.LigneRecette;
import fr.miage.menuswipe.catalogue.domain.Recette;
import fr.miage.menuswipe.catalogue.domain.Unite;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;

/** Builder des jeux de données de test : une recette se lit comme dans la fiche. */
public final class RecetteBuilder {

    private static final int PORTIONS_PAR_DEFAUT = 4;

    private final long id;
    private final String nom;
    private int portions = PORTIONS_PAR_DEFAUT;
    private final List<LigneRecette> lignes = new ArrayList<>();

    private RecetteBuilder(long id, String nom) {
        this.id = id;
        this.nom = nom;
    }

    public static RecetteBuilder recette(long id, String nom) {
        return new RecetteBuilder(id, nom);
    }

    public static Ingredient ingredient(long id, String nom, int taillePaquet) {
        return new Ingredient(id, nom, Unite.G, OptionalInt.of(taillePaquet));
    }

    public static Ingredient ingredientSansPaquet(long id, String nom) {
        return new Ingredient(id, nom, Unite.PIECE, OptionalInt.empty());
    }

    public RecetteBuilder portions(int portions) {
        this.portions = portions;
        return this;
    }

    public RecetteBuilder avec(Ingredient ingredient, int quantite) {
        lignes.add(new LigneRecette(ingredient, quantite));
        return this;
    }

    public Recette construire() {
        return new Recette(id, nom, portions, lignes);
    }

    public RecetteCandidate notee(double utilite) {
        return new RecetteCandidate(construire(), utilite);
    }
}
