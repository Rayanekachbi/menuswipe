package fr.miage.menuswipe.menu.application.service;

import fr.miage.menuswipe.catalogue.application.port.in.ConsulterCatalogue;
import fr.miage.menuswipe.catalogue.domain.Recette;
import fr.miage.menuswipe.menu.application.port.out.MenuRepository;
import fr.miage.menuswipe.menu.application.port.out.PreferencesUtilisateur;
import fr.miage.menuswipe.menu.domain.ComposeurBranchAndBound;
import fr.miage.menuswipe.menu.domain.ComposeurMenu;
import fr.miage.menuswipe.menu.domain.Menu;
import fr.miage.menuswipe.menu.domain.ProblemeComposition;
import fr.miage.menuswipe.menu.domain.PropositionMenu;
import fr.miage.menuswipe.utilisateur.application.port.in.ConsulterUtilisateurs;
import fr.miage.menuswipe.utilisateur.domain.Utilisateur;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Faux adaptateurs en mémoire, branchés sur les ports : les services se testent sans base ni Spring. */
final class FauxAdaptateurs {

    private FauxAdaptateurs() {
    }

    static final class FauxUtilisateurs implements ConsulterUtilisateurs {

        private final Map<Long, Utilisateur> utilisateurs = new HashMap<>();

        FauxUtilisateurs avec(Utilisateur utilisateur) {
            utilisateurs.put(utilisateur.id(), utilisateur);
            return this;
        }

        @Override
        public Optional<Utilisateur> trouver(long identifiant) {
            return Optional.ofNullable(utilisateurs.get(identifiant));
        }
    }

    static final class FauxCatalogue implements ConsulterCatalogue {

        private final Map<Long, Recette> recettes = new TreeMap<>();

        FauxCatalogue avec(Collection<Recette> nouvelles) {
            nouvelles.forEach(recette -> recettes.put(recette.id(), recette));
            return this;
        }

        @Override
        public List<Recette> recettes(Collection<Long> identifiants) {
            return identifiants.stream().distinct().filter(recettes::containsKey).map(recettes::get).toList();
        }

        @Override
        public List<Long> identifiantsRecettes() {
            return List.copyOf(recettes.keySet());
        }
    }

    static final class FaussesPreferences implements PreferencesUtilisateur {

        static final double UTILITE_PAR_DEFAUT = 0.5;

        private List<Long> aimees = List.of();
        private List<Long> jamaisSwipees = List.of();
        private final Map<Long, Double> utilites = new HashMap<>();

        FaussesPreferences aimees(List<Long> recettes) {
            this.aimees = recettes;
            return this;
        }

        FaussesPreferences jamaisSwipees(List<Long> recettes) {
            this.jamaisSwipees = recettes;
            return this;
        }

        FaussesPreferences utilite(long recette, double utilite) {
            utilites.put(recette, utilite);
            return this;
        }

        @Override
        public List<Long> recettesAimees(long utilisateurId) {
            return aimees;
        }

        @Override
        public List<Long> recettesJamaisSwipees(long utilisateurId) {
            return jamaisSwipees;
        }

        @Override
        public Map<Long, Double> utilites(long utilisateurId, Collection<Long> recettes) {
            Map<Long, Double> resultat = new HashMap<>();
            recettes.forEach(id -> resultat.put(id, utilites.getOrDefault(id, UTILITE_PAR_DEFAUT)));
            return resultat;
        }
    }

    static final class FauxMenus implements MenuRepository {

        private final Map<Long, Menu> menus = new HashMap<>();
        private final List<Long> enregistrements = new ArrayList<>();

        @Override
        public Optional<Menu> trouver(long utilisateurId) {
            return Optional.ofNullable(menus.get(utilisateurId));
        }

        @Override
        public boolean enregistrer(long utilisateurId, Menu menu) {
            enregistrements.add(utilisateurId);
            return menus.put(utilisateurId, menu) != null;
        }

        @Override
        public void supprimer(long utilisateurId) {
            menus.remove(utilisateurId);
        }

        @Override
        public void supprimerTous() {
            menus.clear();
        }

        int nombreEnregistrements() {
            return enregistrements.size();
        }
    }

    /** Vrai composeur, qui garde le dernier problème reçu pour vérifier ce que le service lui a transmis. */
    static final class ComposeurEspion implements ComposeurMenu {

        private final ComposeurMenu reel = new ComposeurBranchAndBound();
        private ProblemeComposition dernierProbleme;

        @Override
        public PropositionMenu composer(ProblemeComposition probleme) {
            dernierProbleme = probleme;
            return reel.composer(probleme);
        }

        ProblemeComposition dernierProbleme() {
            return dernierProbleme;
        }
    }
}
