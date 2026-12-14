package fr.miage.menuswipe.importation.adapter.out.site;

import fr.miage.menuswipe.importation.application.port.out.LecteurPage;
import fr.miage.menuswipe.importation.domain.SiteSource;
import java.util.Optional;
import java.util.regex.Pattern;

/** Catégorie « plat principal » de Marmiton : …/plat-principal/, puis …/plat-principal/2, /3… */
public final class ListeurMarmiton extends ListeurPagine {

    private static final String LISTE = "https://www.marmiton.org/recettes/index/categorie/plat-principal/";
    private static final Pattern RECETTE =
            Pattern.compile("https://www\\.marmiton\\.org/recettes/recette_[a-z0-9-]+_\\d+\\.aspx");

    public ListeurMarmiton(LecteurPage lecteur) {
        super(lecteur);
    }

    @Override
    public SiteSource site() {
        return SiteSource.MARMITON;
    }

    @Override
    protected Optional<String> page(int numero) {
        return Optional.of(numero == 1 ? LISTE : LISTE + numero);
    }

    @Override
    protected Pattern adresseRecette() {
        return RECETTE;
    }
}
