package fr.miage.menuswipe.catalogue.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.miage.menuswipe.catalogue.application.port.out.CatalogueEcriture;
import fr.miage.menuswipe.catalogue.domain.CompositionRecette;
import fr.miage.menuswipe.catalogue.domain.Etiquettes;
import fr.miage.menuswipe.catalogue.domain.Ingredient;
import fr.miage.menuswipe.catalogue.domain.IngredientDemande;
import fr.miage.menuswipe.catalogue.domain.NouvelleRecette;
import fr.miage.menuswipe.catalogue.domain.RecetteAjoutee;
import fr.miage.menuswipe.catalogue.domain.Unite;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

class AlimentationCatalogueServiceTest {

    /** Faux stockage en mémoire : il retient les recettes reçues. */
    private static final class CatalogueEnMemoire implements CatalogueEcriture {

        final List<NouvelleRecette> enregistrees = new ArrayList<>();

        @Override
        public List<Ingredient> ingredients() {
            return List.of(new Ingredient(1, "Sel", Unite.PINCEE, OptionalInt.empty()));
        }

        @Override
        public List<CompositionRecette> compositionsRecettesActives() {
            return List.of();
        }

        @Override
        public boolean existeUrl(String url) {
            return enregistrees.stream().anyMatch(recette -> recette.url().equals(url));
        }

        @Override
        public RecetteAjoutee enregistrer(NouvelleRecette recette) {
            enregistrees.add(recette);
            return new RecetteAjoutee(enregistrees.size(), List.of());
        }

        @Override
        public void supprimerRecettesImportees() {
            enregistrees.clear();
        }
    }

    private final CatalogueEnMemoire stockage = new CatalogueEnMemoire();
    private final AlimentationCatalogueService service = new AlimentationCatalogueService(stockage);

    @Test
    void ajouteUneRecettePuisReconnaitSonLien() {
        NouvelleRecette soupe = new NouvelleRecette("Soupe", 2, "750g", "https://www.750g.com/soupe-r1.htm",
                OptionalInt.empty(), Etiquettes.inconnues(),
                List.of(new NouvelleRecette.Ligne(new IngredientDemande.Existant(1), 1)), Optional.empty());

        assertThat(service.ajouter(soupe).recetteId()).isEqualTo(1);
        assertThat(service.contientUrl("https://www.750g.com/soupe-r1.htm")).isTrue();
        assertThat(service.ingredients()).extracting(Ingredient::nom).containsExactly("Sel");
    }

    @Test
    void retirerLesRecettesImporteesOublieLeursLiens() {
        service.ajouter(new NouvelleRecette("Soupe", 2, "750g", "https://www.750g.com/soupe-r1.htm",
                OptionalInt.empty(), Etiquettes.inconnues(),
                List.of(new NouvelleRecette.Ligne(new IngredientDemande.Existant(1), 1)), Optional.empty()));

        service.retirerRecettesImportees();

        assertThat(service.contientUrl("https://www.750g.com/soupe-r1.htm")).isFalse();
    }

    @Test
    void refuseUnLienVideEtUneRecetteAbsente() {
        assertThatThrownBy(() -> service.contientUrl(" ")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.ajouter(null)).isInstanceOf(NullPointerException.class);
        assertThat(stockage.enregistrees).isEmpty();
    }
}
