package fr.miage.menuswipe.importation.domain;

/** Sites de cuisine dont on importe les recettes (F4). */
public enum SiteSource {
    MARMITON("Marmiton"),
    SEPT_CENT_CINQUANTE_G("750g"),
    CUISINE_AZ("Cuisine AZ");

    private final String libelle;

    SiteSource(String libelle) {
        this.libelle = libelle;
    }

    /** Nom affiché, et enregistré comme source de la recette. */
    public String libelle() {
        return libelle;
    }
}
