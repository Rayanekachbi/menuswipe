package fr.miage.menuswipe.catalogue.application.service;

import fr.miage.menuswipe.catalogue.application.port.in.AlimenterCatalogue;
import fr.miage.menuswipe.catalogue.application.port.out.CatalogueEcriture;
import fr.miage.menuswipe.catalogue.domain.CompositionRecette;
import fr.miage.menuswipe.catalogue.domain.Ingredient;
import fr.miage.menuswipe.catalogue.domain.NouvelleRecette;
import fr.miage.menuswipe.catalogue.domain.RecetteAjoutee;
import java.util.List;
import java.util.Objects;

/** Les invariants d'une recette sont vérifiés par {@link NouvelleRecette} : le service relaie le stockage. */
public final class AlimentationCatalogueService implements AlimenterCatalogue {

    private final CatalogueEcriture catalogue;

    public AlimentationCatalogueService(CatalogueEcriture catalogue) {
        this.catalogue = Objects.requireNonNull(catalogue);
    }

    @Override
    public List<Ingredient> ingredients() {
        return catalogue.ingredients();
    }

    @Override
    public List<CompositionRecette> compositionsRecettesActives() {
        return catalogue.compositionsRecettesActives();
    }

    @Override
    public boolean contientUrl(String url) {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("Le lien à chercher est obligatoire.");
        }
        return catalogue.existeUrl(url);
    }

    @Override
    public RecetteAjoutee ajouter(NouvelleRecette recette) {
        return catalogue.enregistrer(Objects.requireNonNull(recette, "La recette à ajouter est obligatoire."));
    }

    @Override
    public void retirerRecettesImportees() {
        catalogue.supprimerRecettesImportees();
    }
}
