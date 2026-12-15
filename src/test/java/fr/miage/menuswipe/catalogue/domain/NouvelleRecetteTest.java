package fr.miage.menuswipe.catalogue.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Invariants d'une recette importée (F4) et de ses étiquettes, vérifiés à la construction. */
class NouvelleRecetteTest {

    private static final String URL = "https://www.marmiton.org/recettes/recette_poulet_1.aspx";
    private static final List<NouvelleRecette.Ligne> POULET =
            List.of(new NouvelleRecette.Ligne(new IngredientDemande.Nouveau("Poulet", Unite.PIECE), 1));

    private static NouvelleRecette recette(String url, List<NouvelleRecette.Ligne> lignes) {
        return new NouvelleRecette("Poulet rôti", 4, "Marmiton", url, OptionalInt.of(60), Etiquettes.inconnues(), lignes,
                Optional.empty());
    }

    @Test
    void nettoieLesTextesEtGardeUneCopieDesLignes() {
        NouvelleRecette recette = new NouvelleRecette("  Poulet rôti ", 4, " Marmiton ", URL, OptionalInt.empty(),
                Etiquettes.inconnues(), POULET, Optional.empty());

        assertThat(recette.nom()).isEqualTo("Poulet rôti");
        assertThat(recette.source()).isEqualTo("Marmiton");
        assertThatThrownBy(() -> recette.lignes().clear()).isInstanceOf(UnsupportedOperationException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"ftp://site.fr/recette", "/recettes/poulet", "https://", "pas une adresse"})
    void refuseUnLienQuiNEstPasUneAdresseHttpAbsolue(String url) {
        assertThatThrownBy(() -> recette(url, POULET)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void refuseUnLienPlusLongQueLaColonne() {
        String tropLong = "https://site.fr/" + "a".repeat(NouvelleRecette.LONGUEUR_URL_MAX);

        assertThatThrownBy(() -> recette(tropLong, POULET)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void refuseUneRecetteSansIngredientOuAvecDeuxFoisLeMeme() {
        List<NouvelleRecette.Ligne> memeExistant = List.of(
                new NouvelleRecette.Ligne(new IngredientDemande.Existant(3), 100),
                new NouvelleRecette.Ligne(new IngredientDemande.Existant(3), 50));
        List<NouvelleRecette.Ligne> memeNouveau = List.of(
                new NouvelleRecette.Ligne(new IngredientDemande.Nouveau("Sel", Unite.PINCEE), 1),
                new NouvelleRecette.Ligne(new IngredientDemande.Nouveau("SEL", Unite.G), 2));

        assertThatThrownBy(() -> recette(URL, List.of())).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> recette(URL, memeExistant)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> recette(URL, memeNouveau)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void unePhotoEstUneAdresseWebAbsolue() {
        assertThatThrownBy(() -> new NouvelleRecette("Poulet", 4, "Marmiton", URL, OptionalInt.empty(),
                Etiquettes.inconnues(), POULET, Optional.of("javascript:alert(1)")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("photo");
        assertThat(new NouvelleRecette("Poulet", 4, "Marmiton", URL, OptionalInt.empty(), Etiquettes.inconnues(),
                POULET, Optional.of("https://assets.afcdn.com/recipe/poulet.jpg")).photo()).isPresent();
    }

    @Test
    void refuseDesPortionsOuUneDureeOuUneQuantiteNulles() {
        assertThatThrownBy(() -> new NouvelleRecette("Poulet", 0, "Marmiton", URL, OptionalInt.empty(),
                Etiquettes.inconnues(), POULET, Optional.empty())).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new NouvelleRecette("Poulet", 4, "Marmiton", URL, OptionalInt.of(0),
                Etiquettes.inconnues(), POULET, Optional.empty())).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new NouvelleRecette.Ligne(new IngredientDemande.Existant(1), 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void refuseUnIngredientDemandeInvalide() {
        assertThatThrownBy(() -> new IngredientDemande.Existant(0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new IngredientDemande.Nouveau(" ", Unite.G)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new IngredientDemande.Nouveau("x".repeat(IngredientDemande.LONGUEUR_NOM_MAX + 1),
                Unite.G)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void uneEtiquetteConnueIndiqueToujoursSonModele() {
        assertThatThrownBy(() -> new Etiquettes(OptionalInt.of(3), OptionalInt.empty(), Optional.empty()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(new Etiquettes(OptionalInt.empty(), OptionalInt.empty(), Optional.of("laya-multilingual")).modele())
                .contains("laya-multilingual");
    }

    @Test
    void unNiveauEstComprisEntreUnEtTrois() {
        assertThatThrownBy(() -> new Etiquettes(OptionalInt.of(0), OptionalInt.empty(), Optional.of("laya")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Etiquettes(OptionalInt.empty(), OptionalInt.of(4), Optional.of("laya")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void leNomDuModeleTientDansSaColonne() {
        assertThatThrownBy(() -> new Etiquettes(OptionalInt.empty(), OptionalInt.empty(),
                Optional.of("m".repeat(Etiquettes.LONGUEUR_MODELE_MAX + 1)))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Etiquettes(OptionalInt.empty(), OptionalInt.empty(), Optional.of(" ")))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
