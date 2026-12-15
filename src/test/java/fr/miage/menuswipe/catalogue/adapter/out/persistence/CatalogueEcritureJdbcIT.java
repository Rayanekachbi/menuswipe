package fr.miage.menuswipe.catalogue.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import fr.miage.menuswipe.catalogue.domain.CompositionRecette;
import fr.miage.menuswipe.catalogue.domain.Etiquettes;
import fr.miage.menuswipe.catalogue.domain.Ingredient;
import fr.miage.menuswipe.catalogue.domain.IngredientDemande;
import fr.miage.menuswipe.catalogue.domain.InformationsRecette;
import fr.miage.menuswipe.catalogue.domain.NouvelleRecette;
import fr.miage.menuswipe.catalogue.domain.RecetteAjoutee;
import fr.miage.menuswipe.catalogue.domain.Unite;
import jakarta.persistence.PersistenceException;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

/** Écriture du catalogue par F4 et lecture des étiquettes, sur le vrai schéma Flyway. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({CatalogueEcritureJdbc.class, ConsultationEtiquettesJdbc.class})
class CatalogueEcritureJdbcIT {

    private static final String URL_POULET = "https://www.marmiton.org/recettes/recette_poulet-it_1.aspx";

    @Autowired
    private CatalogueEcritureJdbc catalogue;

    @Autowired
    private ConsultationEtiquettesJdbc etiquettes;

    @Autowired
    private TestEntityManager entites;

    @Test
    void enregistreLaRecetteSesEtiquettesEtCreeLesIngredientsNouveaux() {
        long beurre = ingredient("Beurre IT", "G");
        NouvelleRecette poulet = new NouvelleRecette("Poulet rôti IT", 4, "Marmiton", URL_POULET, OptionalInt.of(90),
                new Etiquettes(OptionalInt.of(3), OptionalInt.of(2), Optional.of("laya-test")),
                List.of(new NouvelleRecette.Ligne(new IngredientDemande.Existant(beurre), 50),
                        new NouvelleRecette.Ligne(new IngredientDemande.Nouveau("Poulet IT", Unite.PIECE), 1),
                        new NouvelleRecette.Ligne(new IngredientDemande.Nouveau("Sel IT", Unite.PINCEE), 2)),
                Optional.of("https://assets.afcdn.com/recipe/poulet-it.jpg"));

        RecetteAjoutee ajoutee = catalogue.enregistrer(poulet);

        assertThat(ajoutee.ingredientsCrees()).extracting(Ingredient::nom, Ingredient::unite)
                .containsExactly(tuple("Poulet IT", Unite.PIECE),
                        tuple("Sel IT", Unite.PINCEE));
        Object[] recette = ligne("select nom, portions, source, url, active from recette where id = "
                + ajoutee.recetteId());
        assertThat(recette).containsExactly("Poulet rôti IT", 4, "Marmiton", URL_POULET, true);
        assertThat(etiquettes.informations(ajoutee.recetteId())).contains(new InformationsRecette(
                ajoutee.recetteId(), poulet.etiquettes(), OptionalInt.of(90), poulet.photo()));
        assertThat(catalogue.compositionsRecettesActives()).contains(new CompositionRecette(ajoutee.recetteId(),
                "Poulet rôti IT", Set.of(beurre, ajoutee.ingredientsCrees().get(0).id(),
                ajoutee.ingredientsCrees().get(1).id())));
        assertThat(nombre("select count(*) from recette_ingredient where recette_id = " + ajoutee.recetteId()))
                .isEqualTo(3);
    }

    @Test
    void uneRecetteSansEtiquetteNiDureeGardeDesValeursInconnues() {
        RecetteAjoutee ajoutee = catalogue.enregistrer(new NouvelleRecette("Riz IT", 2, "750g",
                "https://www.750g.com/riz-it-r1.htm", OptionalInt.empty(), Etiquettes.inconnues(),
                List.of(new NouvelleRecette.Ligne(new IngredientDemande.Nouveau("Riz IT", Unite.G), 200)),
                Optional.empty()));

        assertThat(etiquettes.informations(ajoutee.recetteId())).contains(
                new InformationsRecette(ajoutee.recetteId(), Etiquettes.inconnues(), OptionalInt.empty(),
                        Optional.empty()));
    }

    @Test
    void reconnaitUneUrlDejaImportee() {
        catalogue.enregistrer(new NouvelleRecette("Soupe IT", 2, "Cuisine AZ",
                "https://www.cuisineaz.com/recettes/soupe-it-1.aspx", OptionalInt.empty(), Etiquettes.inconnues(),
                List.of(new NouvelleRecette.Ligne(new IngredientDemande.Nouveau("Eau IT", Unite.ML), 500)),
                Optional.empty()));

        assertThat(catalogue.existeUrl("https://www.cuisineaz.com/recettes/soupe-it-1.aspx")).isTrue();
        assertThat(catalogue.existeUrl("https://www.cuisineaz.com/recettes/soupe-it-2.aspx")).isFalse();
    }

    @Test
    void lesIngredientsSontRendusParIdentifiantCroissant() {
        long premier = ingredient("Carotte IT", "G");
        long second = ingredient("Tomate IT", "PIECE");

        assertThat(catalogue.ingredients()).extracting(Ingredient::id).containsSubsequence(premier, second);
        assertThat(catalogue.ingredients()).contains(new Ingredient(second, "Tomate IT", Unite.PIECE, OptionalInt.empty()));
    }

    @Test
    void lesRecettesMisesDeCoteNeComptentPasPourLesDoublons() {
        long oeuf = ingredient("Oeuf IT", "PIECE");
        sql("insert into recette (nom, portions, source, active) values ('Omelette IT', 2, 'DEMO', false)");
        sql("insert into recette_ingredient (recette_id, ingredient_id, quantite) "
                + "select id, " + oeuf + ", 3 from recette where nom = 'Omelette IT'");

        assertThat(catalogue.compositionsRecettesActives()).extracting(CompositionRecette::nom)
                .doesNotContain("Omelette IT");
    }

    @Test
    void retirerLesRecettesImporteesGardeLaDemonstrationEtLesIngredients() {
        long oeuf = ingredient("Oeuf IT", "PIECE");
        sql("insert into recette (nom, portions, source, active) values ('Omelette IT', 2, 'DEMO', false)");
        sql("insert into recette_ingredient (recette_id, ingredient_id, quantite) "
                + "select id, " + oeuf + ", 3 from recette where nom = 'Omelette IT'");
        RecetteAjoutee importee = catalogue.enregistrer(new NouvelleRecette("Oeufs brouillés IT", 2, "Marmiton",
                URL_POULET, OptionalInt.empty(), Etiquettes.inconnues(),
                List.of(new NouvelleRecette.Ligne(new IngredientDemande.Existant(oeuf), 4),
                        new NouvelleRecette.Ligne(new IngredientDemande.Nouveau("Ciboulette IT", Unite.PINCEE), 2)),
                Optional.empty()));

        catalogue.supprimerRecettesImportees();

        assertThat(nombre("select count(*) from recette where url is not null")).isZero();
        assertThat(nombre("select count(*) from recette_ingredient where recette_id = " + importee.recetteId()))
                .isZero();
        assertThat(nombre("select count(*) from recette_ingredient ri join recette r on r.id = ri.recette_id "
                + "where r.nom = 'Omelette IT'")).isEqualTo(1);
        assertThat(catalogue.ingredients()).extracting(Ingredient::nom).contains("Oeuf IT", "Ciboulette IT");
    }

    @Test
    void uneRecetteInconnueNAPasDEtiquettes() {
        assertThat(etiquettes.informations(987_654)).isEmpty();
    }

    @Test
    void laBaseAccepteLesUnitesDeLImportEtRefuseLesAutres() {
        ingredient("Huile IT", "CUILLERE_SOUPE");
        ingredient("Vanille IT", "CUILLERE_CAFE");

        assertThatThrownBy(() -> ingredient("Farine IT", "KG")).isInstanceOf(PersistenceException.class);
    }

    @Test
    void laBaseRefuseUnNiveauHorsDeUnATroisEtUneDureeNulle() {
        assertThatThrownBy(() -> sql("insert into recette (nom, portions, source, niveau_prix) "
                + "values ('Prix IT', 2, 'TEST', 4)")).isInstanceOf(PersistenceException.class);
        assertThatThrownBy(() -> sql("insert into recette (nom, portions, source, duree_preparation_minutes) "
                + "values ('Durée IT', 2, 'TEST', 0)")).isInstanceOf(PersistenceException.class);
    }

    private long ingredient(String nom, String unite) {
        sql("insert into ingredient (nom, unite) values ('" + nom + "', '" + unite + "')");
        return nombre("select id from ingredient where nom = '" + nom + "'");
    }

    private void sql(String instruction) {
        entites.getEntityManager().createNativeQuery(instruction).executeUpdate();
    }

    private long nombre(String requete) {
        return ((Number) entites.getEntityManager().createNativeQuery(requete).getSingleResult()).longValue();
    }

    private Object[] ligne(String requete) {
        return (Object[]) entites.getEntityManager().createNativeQuery(requete).getSingleResult();
    }
}
