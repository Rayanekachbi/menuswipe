package fr.miage.menuswipe.comparaison.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.miage.menuswipe.catalogue.application.port.in.ConsulterCatalogue;
import fr.miage.menuswipe.catalogue.domain.Ingredient;
import fr.miage.menuswipe.catalogue.domain.LigneRecette;
import fr.miage.menuswipe.catalogue.domain.Recette;
import fr.miage.menuswipe.catalogue.domain.Unite;
import fr.miage.menuswipe.comparaison.application.port.in.ConsulterComparaisons;
import fr.miage.menuswipe.comparaison.application.port.out.LireReferencesEnvironnementales;
import fr.miage.menuswipe.comparaison.domain.CalculateurSaison;
import fr.miage.menuswipe.comparaison.domain.SelectionneurAlternatives;
import fr.miage.menuswipe.flux.application.port.in.ConsulterPreferencesRecettes;
import fr.miage.menuswipe.utilisateur.domain.Utilisateur;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.Month;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ServiceComparaisonTest {

    private static final Clock DECEMBRE = Clock.fixed(
            Instant.parse("2026-12-06T12:00:00Z"),
            ZoneOffset.UTC);

    private final Recette a = recette(1, 10, Unite.G, 1000);
    private final Recette b = recette(2, 20, Unite.ML, 500);
    private final Recette c = recette(3, 30, Unite.PIECE, 2);

    @Test
    void raccordeLesPreferencesLeCatalogueEtLesCalculs() {
        var service = service(
                Map.of(
                        10L, reference(10, "2", null, null),
                        20L, reference(20, "2", "1.2", null)),
                DECEMBRE);

        var resultat = service.comparer(
                1, 1, SelectionneurAlternatives.Priorite.CARBONE);

        assertEquals(YearMonth.of(2026, 12), resultat.mois());

        assertEquals(
                List.of(2L),
                resultat.resultat().alternatives().stream()
                        .map(SelectionneurAlternatives.Recette::id)
                        .toList());

        assertEquals(
                0,
                new BigDecimal("0.6").compareTo(
                        resultat.resultat().alternatives().getFirst()
                                .carboneParPortion().orElseThrow()));
    }

    @Test
    void neMelangePasLesRecettesAimeesDesUtilisateurs() {
        var service = service(Map.of(), DECEMBRE);

        assertEquals(
                List.of(1L, 2L),
                service.lister(1).recettes().stream()
                        .map(SelectionneurAlternatives.Recette::id)
                        .toList());

        assertEquals(
                List.of(3L),
                service.lister(2).recettes().stream()
                        .map(SelectionneurAlternatives.Recette::id)
                        .toList());

        assertThrows(
                ConsulterComparaisons.RessourceIntrouvable.class,
                () -> service.comparer(
                        1, 3, SelectionneurAlternatives.Priorite.CARBONE));
    }

    @Test
    void uneReferenceAbsenteRendLesIndicateursIndisponibles() {
        var resultat = service(Map.of(), DECEMBRE)
                .lister(1).recettes().getFirst();

        assertTrue(resultat.carboneParPortion().isEmpty());

        assertEquals(
                CalculateurSaison.StatutResultat.INDISPONIBLE,
                resultat.saison().statut());
    }

    @Test
    void uneConversionManquanteNeBloquePasLaSaison() {
        var service = service(
                Map.of(20L, reference(20, "2", null, null)),
                DECEMBRE);

        var resultat = service.lister(1).recettes().get(1);

        assertTrue(resultat.carboneParPortion().isEmpty());

        assertEquals(
                CalculateurSaison.StatutResultat.DISPONIBLE,
                resultat.saison().statut());

        assertEquals(1, resultat.saison().deSaison());
    }

    @Test
    void appliqueLaConversionParPiece() {
        var service = service(
                Map.of(30L, reference(30, "3", null, "80")),
                DECEMBRE);

        var resultat = service.lister(2).recettes().getFirst();

        assertEquals(
                0,
                new BigDecimal("0.24").compareTo(
                        resultat.carboneParPortion().orElseThrow()));
    }

    /** F4 : une cuillère est un volume (15 ml ou 5 ml), une pincée pèse 0,5 g. */
    @Test
    void convertitLesCuilleresEtLesPinceesDeF4() {
        var service = service(
                Map.of(10L, reference(10, "3", "1", null),
                        20L, reference(20, "3", null, null)),
                DECEMBRE,
                List.of(recette(1, 10, Unite.CUILLERE_SOUPE, 2),
                        recette(2, 20, Unite.PINCEE, 4),
                        c));

        var recettes = service.lister(1).recettes();

        // 2 c. à soupe × 15 ml × 1 g/ml = 30 g ; 0,03 kg × 3 / 2 portions
        assertEquals(0, new BigDecimal("0.045").compareTo(
                recettes.get(0).carboneParPortion().orElseThrow()));
        // 4 pincées × 0,5 g = 2 g ; 0,002 kg × 3 / 2 portions
        assertEquals(0, new BigDecimal("0.003").compareTo(
                recettes.get(1).carboneParPortion().orElseThrow()));
    }

    @Test
    void uneCuillereSansMasseVolumiqueResteSansCarbone() {
        var service = service(
                Map.of(10L, reference(10, "3", null, null)),
                DECEMBRE,
                List.of(recette(1, 10, Unite.CUILLERE_CAFE, 2), b, c));

        var recette = service.lister(1).recettes().stream()
                .filter(r -> r.id() == 1)
                .findFirst()
                .orElseThrow();

        assertTrue(recette.carboneParPortion().isEmpty());
    }

    @Test
    void utiliseLeMoisDeParisALaFrontiereDeLAnnee() {
        Clock finAnnee = Clock.fixed(
                Instant.parse("2026-12-31T23:30:00Z"),
                ZoneOffset.UTC);

        var resultat = service(
                Map.of(10L, reference(10, "2", null, null)),
                finAnnee).lister(1);

        assertEquals(YearMonth.of(2027, 1), resultat.mois());
        assertEquals(0, resultat.recettes().getFirst().saison().deSaison());
    }

    @Test
    void unUtilisateurSansReactionObtientUneListeVide() {
        assertTrue(
                service(Map.of(), DECEMBRE).lister(3).recettes().isEmpty());
    }

    @Test
    void refuseUnUtilisateurInconnuOuUnIdentifiantInvalide() {
        var service = service(Map.of(), DECEMBRE);

        assertThrows(
                ConsulterComparaisons.RessourceIntrouvable.class,
                () -> service.lister(99));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.lister(0));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.comparer(
                        1, 0, SelectionneurAlternatives.Priorite.CARBONE));
    }

    @Test
    void refuseUneReferenceAssocieeAuMauvaisIngredient() {
        var service = service(
                Map.of(10L, reference(999, "2", null, null)),
                DECEMBRE);

        assertThrows(
                IllegalStateException.class,
                () -> service.lister(1));
    }

    @Test
    void uneValeurCarboneExigeUneSource() {
        var saison = reference(10, "2", null, null).saison();

        assertThrows(
                IllegalArgumentException.class,
                () -> new LireReferencesEnvironnementales.Reference(
                        Optional.of(BigDecimal.ONE),
                        Optional.empty(),
                        Optional.empty(),
                        saison,
                        "",
                        "",
                        "Calendrier fictif de test"));
    }

    private ServiceComparaison service(
            Map<Long, LireReferencesEnvironnementales.Reference> donnees,
            Clock horloge) {
        return service(donnees, horloge, List.of(a, b, c));
    }

    private ServiceComparaison service(
            Map<Long, LireReferencesEnvironnementales.Reference> donnees,
            Clock horloge,
            List<Recette> recettesDuCatalogue) {

        ConsulterCatalogue catalogue = new ConsulterCatalogue() {
            @Override
            public List<Recette> recettes(Collection<Long> ids) {
                return recettesDuCatalogue.stream()
                        .filter(r -> ids.contains(r.id()))
                        .toList();
            }

            @Override
            public List<Long> identifiantsRecettes() {
                throw new AssertionError(
                        "F3 ne doit pas parcourir tout le catalogue");
            }
        };

        ConsulterPreferencesRecettes preferences =
                new ConsulterPreferencesRecettes() {
                    @Override
                    public Set<String> trouverRecettesAimees(
                            String utilisateurId) {
                        return switch (utilisateurId) {
                            case "1" -> Set.of("1", "2");
                            case "2" -> Set.of("3");
                            default -> Set.of();
                        };
                    }

                    @Override
                    public Set<String> trouverRecettesJamaisPresentees(
                            String id) {
                        throw new AssertionError(
                                "F3 ne demande pas les recettes jamais présentées");
                    }

                    @Override
                    public Map<String, Double> estimerUtilites(
                            String id, List<String> recettes) {
                        throw new AssertionError(
                                "F3 ne demande pas les scores LinUCB");
                    }
                };

        return new ServiceComparaison(
                id -> id >= 1 && id <= 3
                        ? Optional.of(new Utilisateur(id, "Démo", 2))
                        : Optional.empty(),
                preferences,
                catalogue,
                ids -> donnees,
                horloge);
    }

    private static Recette recette(
            long id, long ingredientId, Unite unite, int quantite) {

        var ingredient = new Ingredient(
                ingredientId,
                "Ingrédient " + ingredientId,
                unite,
                OptionalInt.empty());

        return new Recette(
                id,
                "Recette " + id,
                2,
                List.of(new LigneRecette(ingredient, quantite)));
    }

    private static LireReferencesEnvironnementales.Reference reference(
            long id, String facteur, String ml, String piece) {

        return new LireReferencesEnvironnementales.Reference(
                decimal(facteur),
                decimal(ml),
                decimal(piece),
                new CalculateurSaison.Ingredient(
                        id,
                        CalculateurSaison.StatutIngredient.DOCUMENTE,
                        Set.of(Month.DECEMBER)),
                "Facteur fictif de test",
                "Conversion fictive de test",
                "Calendrier fictif de test");
    }

    private static Optional<BigDecimal> decimal(String valeur) {
        return Optional.ofNullable(valeur).map(BigDecimal::new);
    }
}