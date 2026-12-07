package fr.miage.menuswipe.comparaison.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import fr.miage.menuswipe.catalogue.application.port.in.ConsulterCatalogue;
import fr.miage.menuswipe.comparaison.application.port.in.ConsulterComparaisons;
import fr.miage.menuswipe.comparaison.application.port.out.LireReferencesEnvironnementales;
import fr.miage.menuswipe.comparaison.application.service.ServiceComparaison;
import fr.miage.menuswipe.comparaison.domain.CalculateurSaison;
import fr.miage.menuswipe.comparaison.domain.SelectionneurAlternatives;
import fr.miage.menuswipe.flux.application.port.in.ConsulterPreferencesRecettes;
import fr.miage.menuswipe.utilisateur.application.port.in.ConsulterUtilisateurs;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:f3_demo;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1",
        "spring.flyway.locations=classpath:db/migration,classpath:db/demo"
})
@Transactional
class ReferencesDemoIT {

    @Autowired private JdbcTemplate sql;
    @Autowired private DataSource base;
    @Autowired private ConsulterCatalogue catalogue;
    @Autowired private ConsulterUtilisateurs utilisateurs;
    @Autowired private LireReferencesEnvironnementales references;
    @Autowired private ConsulterComparaisons serviceReel;

    @Test
    void chargeLesReferencesEtLesMoisSansModifierLeCatalogue() {
        assertThat(compter("comparaison_reference")).isEqualTo(40);
        assertThat(compter("comparaison_mois_saison")).isEqualTo(73);
        assertThat(compter("recette")).isEqualTo(33);
        assertThat(compter("ingredient")).isEqualTo(40);
        assertThat(sql.queryForObject("""
                select count(*) from comparaison_reference
                where facteur_kg_co2e_par_kg is not null
                """, Integer.class)).isEqualTo(38);
    }

    @Test
    void retrouveLeCalculDocumenteDuCroqueMonsieur() {
        var recette = recette("Croque-monsieur");
        assertThat(recette.carboneParPortion().orElseThrow())
                .isEqualByComparingTo("0.6677");
        assertThat(recette.saison().statut())
                .isEqualTo(CalculateurSaison.StatutResultat.NON_APPLICABLE);
    }

    @Test
    void laRatatouilleADeuxIngredientsDeSaisonSurCinqEnDecembre() {
        var recette = recette("Ratatouille");
        assertThat(recette.saison().deSaison()).isEqualTo(2);
        assertThat(recette.saison().concernes()).isEqualTo(5);
        assertThat(recette.carboneParPortion().orElseThrow())
                .isEqualByComparingTo("0.1999585");
    }

    @Test
    void lesPrioritesProduisentDesComparaisonsExpliqueesParLesDonnees() {
        var service = serviceAvecPreferencesDeTest();
        long ratatouille = recette("Ratatouille").id();
        long bolognaise = recette("Pâtes bolognaise").id();

        assertThat(service.comparer(utilisateur(), bolognaise,
                SelectionneurAlternatives.Priorite.CARBONE)
                .resultat().alternatives())
                .extracting(SelectionneurAlternatives.Recette::id)
                .contains(ratatouille);

        assertThat(service.comparer(utilisateur(), ratatouille,
                SelectionneurAlternatives.Priorite.SAISON)
                .resultat().alternatives())
                .extracting(SelectionneurAlternatives.Recette::id)
                .contains(bolognaise);
    }

    @Test
    void conserveLesInformationsNonDocumenteesCommeIndisponibles() {
        assertThat(recette("Pâtes carbonara").carboneParPortion()).isEmpty();
        assertThat(recette("Tortilla espagnole").saison().statut())
                .isEqualTo(CalculateurSaison.StatutResultat.INDISPONIBLE);
    }

    @Test
    void leScriptPeutEtreRejoueSansDoublons() {
        new ResourceDatabasePopulator(
                new ClassPathResource("db/demo/R__references_f3.sql"))
                .execute(base);

        assertThat(compter("comparaison_reference")).isEqualTo(40);
        assertThat(compter("comparaison_mois_saison")).isEqualTo(73);
        assertThat(compter("recette")).isEqualTo(33);
        assertThat(recette("Croque-monsieur").carboneParPortion().orElseThrow())
                .isEqualByComparingTo("0.6677");
    }

    @Test
    void lesReferencesNeCreentAucuneReactionDansF1() {
        assertThat(serviceReel.lister(utilisateur()).recettes()).isEmpty();
        assertThat(compter("reaction")).isZero();
    }

    private SelectionneurAlternatives.Recette recette(String nom) {
        return serviceAvecPreferencesDeTest()
                .lister(utilisateur()).recettes().stream()
                .filter(recette -> recette.nom().equals(nom))
                .findFirst().orElseThrow();
    }

    private ServiceComparaison serviceAvecPreferencesDeTest() {
        // Seulement pour ces tests : toutes les recettes sont considerees aimees.
        // Aucune reaction n'est ajoutee dans la base.
        ConsulterPreferencesRecettes preferences =
                new ConsulterPreferencesRecettes() {
            @Override
            public Set<String> trouverRecettesAimees(String utilisateurId) {
                return catalogue.identifiantsRecettes().stream()
                        .map(String::valueOf)
                        .collect(Collectors.toSet());
            }

            @Override
            public Set<String> trouverRecettesJamaisPresentees(
                    String utilisateurId) {
                throw new AssertionError("Non utilise par F3");
            }

            @Override
            public Map<String, Double> estimerUtilites(
                    String utilisateurId, List<String> ids) {
                throw new AssertionError("Non utilise par F3");
            }
        };

        return new ServiceComparaison(
                utilisateurs, preferences, catalogue, references,
                Clock.fixed(
                        Instant.parse("2026-12-07T12:00:00Z"),
                        ZoneOffset.UTC));
    }

    private long utilisateur() {
        return sql.queryForObject(
                "select id from utilisateur where nom = ?",
                Long.class, "Utilisateur démo");
    }

    private int compter(String table) {
        // Noms constants dans ce test, aucune entree utilisateur.
        return sql.queryForObject(
                "select count(*) from " + table, Integer.class);
    }
}