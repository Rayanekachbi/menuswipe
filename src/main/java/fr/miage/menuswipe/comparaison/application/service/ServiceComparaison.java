package fr.miage.menuswipe.comparaison.application.service;

import fr.miage.menuswipe.catalogue.application.port.in.ConsulterCatalogue;
import fr.miage.menuswipe.catalogue.domain.Recette;
import fr.miage.menuswipe.comparaison.application.port.in.ConsulterComparaisons;
import fr.miage.menuswipe.comparaison.application.port.out.LireReferencesEnvironnementales;
import fr.miage.menuswipe.comparaison.domain.CalculateurCarbone;
import fr.miage.menuswipe.comparaison.domain.CalculateurSaison;
import fr.miage.menuswipe.comparaison.domain.SelectionneurAlternatives;
import fr.miage.menuswipe.flux.application.port.in.ConsulterPreferencesRecettes;
import fr.miage.menuswipe.utilisateur.application.port.in.ConsulterUtilisateurs;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Month;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/** Assemble les lectures et les calculs, sans dépendance à Spring. */
public final class ServiceComparaison implements ConsulterComparaisons {

    private final ConsulterUtilisateurs utilisateurs;
    private final ConsulterPreferencesRecettes preferences;
    private final ConsulterCatalogue catalogue;
    private final LireReferencesEnvironnementales references;
    private final Clock horloge;

    private static final BigDecimal ML_PAR_CUILLERE_SOUPE = BigDecimal.valueOf(15);
    private static final BigDecimal ML_PAR_CUILLERE_CAFE = BigDecimal.valueOf(5);
    private static final BigDecimal GRAMMES_PAR_PINCEE = new BigDecimal("0.5");

    private final CalculateurCarbone carbone = new CalculateurCarbone();
    private final CalculateurSaison saison = new CalculateurSaison();
    private final SelectionneurAlternatives selectionneur =
            new SelectionneurAlternatives();

    public ServiceComparaison(
            ConsulterUtilisateurs utilisateurs,
            ConsulterPreferencesRecettes preferences,
            ConsulterCatalogue catalogue,
            LireReferencesEnvironnementales references,
            Clock horloge) {

        this.utilisateurs = Objects.requireNonNull(utilisateurs);
        this.preferences = Objects.requireNonNull(preferences);
        this.catalogue = Objects.requireNonNull(catalogue);
        this.references = Objects.requireNonNull(references);
        this.horloge = Objects.requireNonNull(horloge)
                .withZone(ZoneId.of("Europe/Paris"));
    }

    @Override
    public RecettesDuMois lister(long utilisateurId) {
        if (utilisateurId <= 0) {
            throw new IllegalArgumentException(
                    "L'identifiant utilisateur doit être positif");
        }

        if (utilisateurs.trouver(utilisateurId).isEmpty()) {
            throw new RessourceIntrouvable("Utilisateur inconnu");
        }

        YearMonth mois = YearMonth.now(horloge);

        Set<Long> aimees = preferences
                .trouverRecettesAimees(Long.toString(utilisateurId))
                .stream()
                .map(Long::valueOf)
                .collect(Collectors.toSet());

        if (aimees.isEmpty()) {
            return new RecettesDuMois(mois, List.of());
        }

        List<Recette> recettes = catalogue.recettes(aimees).stream()
                .filter(recette -> aimees.contains(recette.id()))
                .sorted(Comparator.comparingLong(Recette::id))
                .toList();

        Set<Long> ingredients = recettes.stream()
                .flatMap(recette -> recette.lignes().stream())
                .map(ligne -> ligne.ingredient().id())
                .collect(Collectors.toSet());

        Map<Long, LireReferencesEnvironnementales.Reference> donnees =
                ingredients.isEmpty()
                        ? Map.of()
                        : Map.copyOf(references.lire(Set.copyOf(ingredients)));

        return new RecettesDuMois(
                mois,
                recettes.stream()
                        .map(recette -> evaluer(recette, donnees, mois.getMonth()))
                        .toList());
    }

    @Override
    public ComparaisonDuMois comparer(
            long utilisateurId,
            long recetteId,
            SelectionneurAlternatives.Priorite priorite) {

        Objects.requireNonNull(priorite, "priorite");

        if (recetteId <= 0) {
            throw new IllegalArgumentException(
                    "L'identifiant recette doit être positif");
        }

        RecettesDuMois consultation = lister(utilisateurId);

        if (consultation.recettes().stream()
                .noneMatch(recette -> recette.id() == recetteId)) {
            throw new RessourceIntrouvable(
                    "Recette absente des recettes aimées disponibles");
        }

        return new ComparaisonDuMois(
                consultation.mois(),
                selectionneur.comparer(
                        recetteId,
                        consultation.recettes(),
                        priorite));
    }

    private SelectionneurAlternatives.Recette evaluer(
            Recette recette,
            Map<Long, LireReferencesEnvironnementales.Reference> donnees,
            Month mois) {

        List<CalculateurCarbone.Ligne> lignesCarbone = new ArrayList<>();
        List<CalculateurSaison.Ingredient> ingredientsSaison = new ArrayList<>();

        for (var ligne : recette.lignes()) {
            long id = ligne.ingredient().id();
            var reference = donnees.get(id);

            if (reference != null && reference.saison().id() != id) {
                throw new IllegalStateException(
                        "Référence associée au mauvais ingrédient");
            }

            Optional<BigDecimal> facteur = reference == null
                    ? Optional.empty()
                    : reference.facteurKgCo2eParKg();

            Optional<BigDecimal> masse = switch (ligne.ingredient().unite()) {
                case G -> Optional.of(BigDecimal.ONE);
                case ML -> reference == null
                        ? Optional.empty()
                        : reference.grammesParMl();
                case PIECE -> reference == null
                        ? Optional.empty()
                        : reference.grammesParPiece();
                // unités de F4 : mêmes équivalences qu'à l'import, une cuillère est un volume
                case CUILLERE_SOUPE -> masseDUnVolume(reference, ML_PAR_CUILLERE_SOUPE);
                case CUILLERE_CAFE -> masseDUnVolume(reference, ML_PAR_CUILLERE_CAFE);
                case PINCEE -> Optional.of(GRAMMES_PAR_PINCEE);
            };

            lignesCarbone.add(
                    new CalculateurCarbone.Ligne(
                            ligne.quantite(), masse, facteur));

            ingredientsSaison.add(reference == null
                    ? new CalculateurSaison.Ingredient(
                            id,
                            CalculateurSaison.StatutIngredient.INCONNU,
                            Set.of())
                    : reference.saison());
        }

        return new SelectionneurAlternatives.Recette(
                recette.id(),
                recette.nom(),
                carbone.estimerParPortion(lignesCarbone, recette.portions()),
                saison.evaluer(ingredientsSaison, mois));
    }

    /** Masse d'une mesure en ml : inconnue sans masse volumique de référence, comme pour une ligne en ML. */
    private static Optional<BigDecimal> masseDUnVolume(LireReferencesEnvironnementales.Reference reference,
                                                       BigDecimal millilitres) {
        return reference == null
                ? Optional.empty()
                : reference.grammesParMl().map(millilitres::multiply);
    }
}
