package fr.miage.menuswipe.importation.adapter.out.site;

import fr.miage.menuswipe.importation.application.port.out.LecteurPage;
import fr.miage.menuswipe.importation.domain.SiteSource;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Plats de 750g. Le site ne pagine pas sa liste (« ?page=2 » renvoie la page 1) : ses « pages » sont
 * les sous-catégories de /recettes-plats/, dans l'ordre de son menu.
 */
public final class ListeurSeptCentCinquanteG extends ListeurPagine {

    private static final String LISTE = "https://www.750g.com/recettes-plats/";
    private static final List<String> CATEGORIES = List.of("traditionnels", "pates", "riz", "viandes",
            "produits-mer", "legumes", "cereales", "fromages", "restauration-rapide", "desserts-sales");
    private static final Pattern RECETTE = Pattern.compile("https://www\\.750g\\.com/[a-z0-9-]+-r\\d+\\.htm");

    public ListeurSeptCentCinquanteG(LecteurPage lecteur) {
        super(lecteur);
    }

    @Override
    public SiteSource site() {
        return SiteSource.SEPT_CENT_CINQUANTE_G;
    }

    @Override
    protected Optional<String> page(int numero) {
        return numero <= CATEGORIES.size()
                ? Optional.of(LISTE + CATEGORIES.get(numero - 1) + "/")
                : Optional.empty();
    }

    @Override
    protected Pattern adresseRecette() {
        return RECETTE;
    }
}
