package fr.miage.menuswipe.importation.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class LectureRecetteTest {

    private static final String URL = "https://www.marmiton.org/recettes/recette_poulet-roti_1.aspx";

    @ParameterizedTest(name = "« {0} » → {1} portions")
    @CsvSource({"4 personnes, 4", "Pour 6 à 8 parts, 6", "4, 4", "50, 50"})
    void litLePremierEntierDuRendement(String rendement, int portions) {
        assertThat(LectureRecette.lire(URL, donnees(rendement, "PT45M")).portions()).isEqualTo(portions);
    }

    @ParameterizedTest(name = "« {0} »")
    @ValueSource(strings = {"quelques personnes", "0 personne", "500 g", ""})
    void rejetteDesPortionsIllisiblesOuInvraisemblables(String rendement) {
        assertThatThrownBy(() -> LectureRecette.lire(URL, donnees(rendement, null)))
                .isInstanceOf(RecetteRejeteeException.class)
                .hasMessageContaining("portions");
    }

    @Test
    void rejetteUneRecetteSansNomOuSansIngredient() {
        DonneesRecette sansNom = new DonneesRecette(Optional.of(" "), Optional.of("4"), List.of("sel"),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
        DonneesRecette sansIngredient = new DonneesRecette(Optional.of("Soupe"), Optional.of("4"), List.of(" "),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

        assertThatThrownBy(() -> LectureRecette.lire(URL, sansNom)).isInstanceOf(RecetteRejeteeException.class);
        assertThatThrownBy(() -> LectureRecette.lire(URL, sansIngredient)).isInstanceOf(RecetteRejeteeException.class);
    }

    @ParameterizedTest(name = "« {0} » → « {1} »")
    @CsvSource(delimiter = '|', value = {
            "Lasagnes à la bolognaise : la meilleure recette | Lasagnes à la bolognaise",
            "Tartiflette : la vraie recette : la meilleure recette | Tartiflette",
            "Blanquette de veau : Recette traditionnelle | Blanquette de veau",
            "Poulet : sauce moutarde : la meilleure recette | Poulet : sauce moutarde",
            "Recette du poulet rôti | Recette du poulet rôti",
            "Gratin : façon grand-mère | Gratin : façon grand-mère",
            ": la meilleure recette | : la meilleure recette"})
    void retireLeSuffixeDestineAuxMoteursDeRecherche(String nomDuSite, String nomGarde) {
        DonneesRecette donnees = new DonneesRecette(Optional.of(nomDuSite), Optional.of("4"), List.of("sel"),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

        assertThat(LectureRecette.lire(URL, donnees).nom()).isEqualTo(nomGarde);
    }

    @ParameterizedTest(name = "« {0} » → {1} min")
    @CsvSource({"PT1H15M, 75", "PT45M, 45", "P0DT1H, 60", "PT2H, 120", "P1D, 1440", "PT30M15S, 30"})
    void litLesDureesIso8601(String duree, int minutes) {
        assertThat(LectureRecette.minutes(duree)).hasValue(minutes);
    }

    @Test
    void uneDureeIllisibleOuNulleEstAbsente() {
        assertThat(LectureRecette.minutes("45 minutes")).isEmpty();
        assertThat(LectureRecette.minutes("PT0M")).isEmpty();
        assertThat(LectureRecette.minutes("P")).isEmpty();
    }

    @Test
    void sansDureeTotaleOnAdditionnePreparationEtCuisson() {
        DonneesRecette donnees = new DonneesRecette(Optional.of("Gratin"), Optional.of("4"), List.of("sel"),
                Optional.empty(), Optional.of("PT20M"), Optional.of("PT1H"), Optional.empty());

        assertThat(LectureRecette.lire(URL, donnees).dureeMinutes()).hasValue(80);
    }

    @ParameterizedTest(name = "« {0} » → {1}")
    @CsvSource(delimiter = '|', textBlock = """
            https://assets.afcdn.com/recipe/poulet.jpg | https://assets.afcdn.com/recipe/poulet.jpg
            /img/poulet.jpg                            | https://www.marmiton.org/img/poulet.jpg
            //assets.afcdn.com/poulet.jpg              | https://assets.afcdn.com/poulet.jpg
            """)
    void gardeLaPhotoEnAdresseAbsolue(String image, String photo) {
        assertThat(LectureRecette.lire(URL, avecImage(image)).photo()).contains(photo);
    }

    @ParameterizedTest(name = "« {0} »")
    @ValueSource(strings = {"javascript:alert(1)", "data:image/png;base64,AAAA", "ftp://exemple.fr/a.jpg",
            "pas une adresse [x]"})
    void ignoreUnePhotoQuiNEstPasUneAdresseWebSansRejeterLaRecette(String image) {
        RecetteExtraite recette = LectureRecette.lire(URL, avecImage(image));

        assertThat(recette.photo()).isEmpty();
        assertThat(recette.nom()).isEqualTo("Poulet rôti");
    }

    @Test
    void ignoreUnePhotoTropLonguePourLaBase() {
        String longue = "https://exemple.fr/" + "a".repeat(LectureRecette.LONGUEUR_PHOTO_MAX);

        assertThat(LectureRecette.lire(URL, avecImage(longue)).photo()).isEmpty();
    }

    private static DonneesRecette avecImage(String image) {
        return new DonneesRecette(Optional.of("Poulet rôti"), Optional.of("4"), List.of("1 poulet"),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(image));
    }

    private static DonneesRecette donnees(String rendement, String duree) {
        return new DonneesRecette(Optional.of("Poulet rôti"), Optional.of(rendement),
                List.of("1 poulet", "50 g de beurre"), Optional.ofNullable(duree), Optional.empty(), Optional.empty(),
                Optional.empty());
    }
}
