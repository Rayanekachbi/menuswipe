package fr.miage.menuswipe.menu.application.service;

import fr.miage.menuswipe.catalogue.application.port.in.ConsulterCatalogue;
import fr.miage.menuswipe.catalogue.domain.Recette;
import fr.miage.menuswipe.menu.application.port.in.GenererMenu;
import fr.miage.menuswipe.menu.application.port.out.PreferencesUtilisateur;
import fr.miage.menuswipe.menu.domain.ComposeurMenu;
import fr.miage.menuswipe.menu.domain.Echantillonnage;
import fr.miage.menuswipe.menu.domain.LimitesMenu;
import fr.miage.menuswipe.menu.domain.ParametresGeneration;
import fr.miage.menuswipe.menu.domain.PasAssezDeRecettesAimeesException;
import fr.miage.menuswipe.menu.domain.PasAssezDeRecettesJamaisSwipeesException;
import fr.miage.menuswipe.menu.domain.ProblemeComposition;
import fr.miage.menuswipe.menu.domain.PropositionMenu;
import fr.miage.menuswipe.menu.domain.RecetteCandidate;
import fr.miage.menuswipe.utilisateur.application.port.in.ConsulterUtilisateurs;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.random.RandomGenerator;
import java.util.stream.Stream;

/**
 * Génération d'une proposition de menu (fiche F2, déroulement principal, étapes 1 à 3) :
 * tirage des candidates parmi les recettes aimées, tirage des repas aventure, puis composition.
 */
public final class GenerationMenuService implements GenererMenu {

    private final Socle socle;
    private final PreferencesUtilisateur preferences;
    private final ComposeurMenu composeur;
    private final double penaliteRestes;
    private final RandomGenerator alea;

    public GenerationMenuService(ConsulterUtilisateurs utilisateurs, ConsulterCatalogue catalogue,
                                 PreferencesUtilisateur preferences, ComposeurMenu composeur,
                                 double penaliteRestes, RandomGenerator alea) {
        this.socle = new Socle(utilisateurs, catalogue);
        this.preferences = Objects.requireNonNull(preferences);
        this.composeur = Objects.requireNonNull(composeur);
        this.penaliteRestes = penaliteRestes;
        this.alea = Objects.requireNonNull(alea);
    }

    @Override
    public PropositionMenu generer(long utilisateurId, ParametresGeneration parametres) {
        Objects.requireNonNull(parametres, "Les paramètres de génération sont obligatoires.");
        socle.verifierUtilisateur(utilisateurId);

        List<Long> candidates = tirerCandidates(utilisateurId);
        List<Long> repasAventure = tirerRepasAventure(utilisateurId, parametres.nombreRepasAventure());

        List<Long> toutes = Stream.concat(candidates.stream(), repasAventure.stream()).toList();
        Map<Long, Double> utilites = preferences.utilites(utilisateurId, toutes);
        Map<Long, Recette> recettes = socle.recettesParIdentifiant(toutes);

        ProblemeComposition probleme = new ProblemeComposition(
                noter(candidates, recettes, utilites),
                noter(repasAventure, recettes, utilites),
                parametres.nombreRepas(), parametres.nombrePersonnes(), penaliteRestes);
        return composeur.composer(probleme);
    }

    private List<Long> tirerCandidates(long utilisateurId) {
        List<Long> aimees = distinctes(preferences.recettesAimees(utilisateurId));
        if (aimees.size() < LimitesMenu.SEUIL_RECETTES_AIMEES) {
            throw new PasAssezDeRecettesAimeesException(aimees.size(), LimitesMenu.SEUIL_RECETTES_AIMEES);
        }
        int taille = Math.min(aimees.size(), LimitesMenu.TAILLE_MAX_ECHANTILLON);
        return Echantillonnage.tirerSansRemise(aimees, taille, alea);
    }

    private List<Long> tirerRepasAventure(long utilisateurId, int nombreRepasAventure) {
        if (nombreRepasAventure == 0) {
            return List.of();
        }
        List<Long> jamaisSwipees = distinctes(preferences.recettesJamaisSwipees(utilisateurId));
        if (jamaisSwipees.size() < nombreRepasAventure) {
            throw new PasAssezDeRecettesJamaisSwipeesException(jamaisSwipees.size(), nombreRepasAventure);
        }
        return Echantillonnage.tirerSansRemise(jamaisSwipees, nombreRepasAventure, alea);
    }

    private static List<RecetteCandidate> noter(List<Long> identifiants, Map<Long, Recette> recettes,
                                                Map<Long, Double> utilites) {
        return identifiants.stream()
                .map(id -> new RecetteCandidate(exiger(recettes, id, "absente du catalogue"),
                        exiger(utilites, id, "sans utilité fournie par F1")))
                .toList();
    }

    /** Une absence ici est une incohérence entre F1 et le catalogue, pas une erreur de l'utilisateur. */
    private static <V> V exiger(Map<Long, V> valeurs, long id, String probleme) {
        V valeur = valeurs.get(id);
        if (valeur == null) {
            throw new IllegalStateException("La recette " + id + " est " + probleme + ".");
        }
        return valeur;
    }

    private static List<Long> distinctes(List<Long> identifiants) {
        return List.copyOf(new LinkedHashSet<>(identifiants));
    }
}
