package fr.miage.menuswipe.comparaison.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.miage.menuswipe.comparaison.domain.CalculateurSaison;
import jakarta.persistence.PersistenceException;
import java.time.Month;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(ReferencesEnvironnementalesPersistance.class)
class ReferencesEnvironnementalesPersistanceIT {

    @Autowired
    private ReferencesEnvironnementalesPersistance persistance;

    @Autowired
    private TestEntityManager entites;

    @BeforeEach
    void preparer() {
        sql("""
                insert into ingredient (id, nom, unite)
                values (901, 'Ingredient F3 A', 'ML'),
                       (902, 'Ingredient F3 B', 'PIECE')
                """);

        // Données fictives réservées aux tests.
        sql("""
                insert into comparaison_reference
                (ingredient_id, facteur_kg_co2e_par_kg, grammes_par_ml,
                 statut_saison, source_carbone, source_conversion, source_saison)
                values (901, 2.5, 1.2, 'DOCUMENTE', 'Facteur fictif',
                        'Conversion fictive', 'Calendrier fictif')
                """);

        sql("""
                insert into comparaison_reference (ingredient_id, statut_saison)
                values (902, 'INCONNU')
                """);

        sql("""
                insert into comparaison_mois_saison (ingredient_id, mois)
                values (901, 1), (901, 12)
                """);

        entites.flush();
        entites.clear();
    }

    @Test
    void relitLesValeursLesSourcesEtLesMoisDemandes() {
        var resultat = persistance.lire(Set.of(901L, 999L));

        assertThat(resultat).containsOnlyKeys(901L);

        var reference = resultat.get(901L);

        assertThat(reference.facteurKgCo2eParKg().orElseThrow())
                .isEqualByComparingTo("2.5");

        assertThat(reference.grammesParMl().orElseThrow())
                .isEqualByComparingTo("1.2");

        assertThat(reference.grammesParPiece()).isEmpty();

        assertThat(reference.saison().statut())
                .isEqualTo(CalculateurSaison.StatutIngredient.DOCUMENTE);

        assertThat(reference.saison().moisDeSaison())
                .containsExactlyInAnyOrder(Month.JANUARY, Month.DECEMBER);

        assertThat(reference.sourceCarbone()).isEqualTo("Facteur fictif");
        assertThat(reference.sourceConversion()).isEqualTo("Conversion fictive");
        assertThat(reference.sourceSaison()).isEqualTo("Calendrier fictif");
    }

    @Test
    void preserveLesInformationsInconnuesSansLesTransformerEnZero() {
        var reference = persistance.lire(Set.of(902L)).get(902L);

        assertThat(reference.facteurKgCo2eParKg()).isEmpty();
        assertThat(reference.grammesParMl()).isEmpty();
        assertThat(reference.grammesParPiece()).isEmpty();

        assertThat(reference.saison().statut())
                .isEqualTo(CalculateurSaison.StatutIngredient.INCONNU);

        assertThat(reference.saison().moisDeSaison()).isEmpty();
    }

    @Test
    void distingueZeroDocumenteEtSaisonNonApplicable() {
        sql("""
                update comparaison_reference
                set facteur_kg_co2e_par_kg = 0,
                    grammes_par_piece = 80,
                    source_carbone = 'Zero fictif documente',
                    source_conversion = 'Masse fictive',
                    statut_saison = 'NON_APPLICABLE'
                where ingredient_id = 902
                """);

        var reference = persistance.lire(Set.of(902L)).get(902L);

        assertThat(reference.facteurKgCo2eParKg().orElseThrow()).isZero();

        assertThat(reference.grammesParPiece().orElseThrow())
                .isEqualByComparingTo("80");

        assertThat(reference.saison().statut())
                .isEqualTo(CalculateurSaison.StatutIngredient.NON_APPLICABLE);
    }

    @Test
    void accepteUneDemandeVide() {
        assertThat(persistance.lire(Set.of())).isEmpty();
    }

    @Test
    void refuseUnFacteurNegatif() {
        assertThatThrownBy(() -> sql("""
                update comparaison_reference
                set facteur_kg_co2e_par_kg = -1
                where ingredient_id = 901
                """))
                .isInstanceOf(PersistenceException.class);
    }

    @Test
    void refuseUneConversionNulle() {
        assertThatThrownBy(() -> sql("""
                update comparaison_reference
                set grammes_par_ml = 0
                where ingredient_id = 901
                """))
                .isInstanceOf(PersistenceException.class);
    }

    @Test
    void refuseUnMoisHorsCalendrier() {
        assertThatThrownBy(() -> sql("""
                insert into comparaison_mois_saison (ingredient_id, mois)
                values (901, 13)
                """))
                .isInstanceOf(PersistenceException.class);
    }

    @Test
    void refuseUnMoisEnDouble() {
        assertThatThrownBy(() -> sql("""
                insert into comparaison_mois_saison (ingredient_id, mois)
                values (901, 12)
                """))
                .isInstanceOf(PersistenceException.class);
    }

    @Test
    void refuseUneReferencePourUnIngredientAbsent() {
        assertThatThrownBy(() -> sql("""
                insert into comparaison_reference (ingredient_id, statut_saison)
                values (999, 'INCONNU')
                """))
                .isInstanceOf(PersistenceException.class);
    }

    @Test
    void refuseUnFacteurSansSource() {
        assertThatThrownBy(() -> sql("""
                update comparaison_reference
                set source_carbone = ' '
                where ingredient_id = 901
                """))
                .isInstanceOf(PersistenceException.class);
    }

    private void sql(String requete) {
        entites.getEntityManager()
                .createNativeQuery(requete)
                .executeUpdate();
    }
}