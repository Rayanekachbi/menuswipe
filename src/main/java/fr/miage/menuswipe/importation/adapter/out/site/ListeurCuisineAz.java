package fr.miage.menuswipe.importation.adapter.out.site;

import fr.miage.menuswipe.importation.application.port.out.LecteurPage;
import fr.miage.menuswipe.importation.domain.SiteSource;
import java.util.Optional;
import java.util.regex.Pattern;

/** Catégorie « plats » de Cuisine AZ : …/plats-cat48816, puis ?page=2, ?page=3… */
public final class ListeurCuisineAz extends ListeurPagine {

    private static final String LISTE = "https://www.cuisineaz.com/categories/plats-cat48816";
    private static final Pattern RECETTE =
            Pattern.compile("https://www\\.cuisineaz\\.com/recettes/[a-z0-9-]+-\\d+\\.aspx");

    public ListeurCuisineAz(LecteurPage lecteur) {
        super(lecteur);
    }

    @Override
    public SiteSource site() {
        return SiteSource.CUISINE_AZ;
    }

    @Override
    protected Optional<String> page(int numero) {
        return Optional.of(numero == 1 ? LISTE : LISTE + "?page=" + numero);
    }

    @Override
    protected Pattern adresseRecette() {
        return RECETTE;
    }
}
