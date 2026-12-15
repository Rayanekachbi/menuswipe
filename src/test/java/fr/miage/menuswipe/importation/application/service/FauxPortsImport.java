package fr.miage.menuswipe.importation.application.service;

import fr.miage.menuswipe.catalogue.application.port.in.AlimenterCatalogue;
import fr.miage.menuswipe.catalogue.domain.CompositionRecette;
import fr.miage.menuswipe.catalogue.domain.Etiquettes;
import fr.miage.menuswipe.catalogue.domain.Ingredient;
import fr.miage.menuswipe.catalogue.domain.IngredientDemande;
import fr.miage.menuswipe.catalogue.domain.NouvelleRecette;
import fr.miage.menuswipe.catalogue.domain.RecetteAjoutee;
import fr.miage.menuswipe.importation.application.port.out.DepotCurseurs;
import fr.miage.menuswipe.importation.application.port.out.DepotImports;
import fr.miage.menuswipe.importation.application.port.out.EffaceurProfils;
import fr.miage.menuswipe.importation.application.port.out.EtiqueteurRecette;
import fr.miage.menuswipe.importation.application.port.out.ExtracteurRecette;
import fr.miage.menuswipe.importation.application.port.out.JournalImport;
import fr.miage.menuswipe.importation.application.port.out.LecteurPage;
import fr.miage.menuswipe.importation.application.port.out.ListeurRecettes;
import fr.miage.menuswipe.importation.domain.DonneesRecette;
import fr.miage.menuswipe.importation.domain.PageIndisponibleException;
import fr.miage.menuswipe.importation.domain.SiteSource;
import fr.miage.menuswipe.importation.domain.etiquetage.EtiquetageIndisponibleException;
import fr.miage.menuswipe.importation.domain.etiquetage.RecetteAEtiqueter;
import fr.miage.menuswipe.importation.domain.suivi.CurseurImport;
import fr.miage.menuswipe.importation.domain.suivi.Import;
import fr.miage.menuswipe.importation.domain.suivi.IssueRecette;
import fr.miage.menuswipe.importation.domain.suivi.StatutImport;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;

/** Faux adaptateurs en mémoire branchés sur les ports de l'import : ni réseau, ni base, ni Spring. */
final class FauxPortsImport {

    /** Photo de toutes les fausses pages de recette. */
    static final String PHOTO = "https://assets.afcdn.com/recipe/photo.jpg";

    private FauxPortsImport() {
    }

    static final class Catalogue implements AlimenterCatalogue {

        final List<Ingredient> ingredients = new ArrayList<>();
        final Map<String, NouvelleRecette> recettesParUrl = new LinkedHashMap<>();
        final List<CompositionRecette> compositions = new ArrayList<>();
        /** Le retrait échoue, comme si une proposition désignait encore une recette. */
        boolean retraitEnPanne;
        private long prochainIngredient = 100;
        private long prochaineRecette = 1;

        @Override
        public List<Ingredient> ingredients() {
            return List.copyOf(ingredients);
        }

        @Override
        public List<CompositionRecette> compositionsRecettesActives() {
            return List.copyOf(compositions);
        }

        @Override
        public boolean contientUrl(String url) {
            return recettesParUrl.containsKey(url);
        }

        @Override
        public RecetteAjoutee ajouter(NouvelleRecette recette) {
            List<Ingredient> crees = new ArrayList<>();
            Set<Long> identifiants = new HashSet<>();
            for (NouvelleRecette.Ligne ligne : recette.lignes()) {
                switch (ligne.ingredient()) {
                    case IngredientDemande.Existant existant -> identifiants.add(existant.id());
                    case IngredientDemande.Nouveau nouveau -> {
                        Ingredient cree = new Ingredient(prochainIngredient++, nouveau.nom(), nouveau.unite(),
                                OptionalInt.empty());
                        ingredients.add(cree);
                        crees.add(cree);
                        identifiants.add(cree.id());
                    }
                }
            }
            long id = prochaineRecette++;
            recettesParUrl.put(recette.url(), recette);
            compositions.add(new CompositionRecette(id, recette.nom(), identifiants));
            return new RecetteAjoutee(id, crees);
        }

        /** Toutes les recettes de ce faux catalogue sont importées ; les ingrédients restent. */
        @Override
        public void retirerRecettesImportees() {
            if (retraitEnPanne) {
                throw new IllegalStateException("une proposition désigne encore une recette");
            }
            recettesParUrl.clear();
            compositions.clear();
        }
    }

    static final class Listeur implements ListeurRecettes {

        final List<String> urls = new ArrayList<>();
        boolean enPanne;

        @Override
        public SiteSource site() {
            return SiteSource.MARMITON;
        }

        @Override
        public List<String> lister(int debut, int nombre) {
            if (enPanne) {
                throw new PageIndisponibleException("liste illisible");
            }
            return List.copyOf(urls.subList(Math.min(debut, urls.size()), Math.min(debut + nombre, urls.size())));
        }
    }

    /** La « page » d'une URL est l'URL elle-même : l'extracteur y retrouve les données préparées. */
    static final class Pages implements LecteurPage, ExtracteurRecette {

        final Map<String, DonneesRecette> recettes = new HashMap<>();
        final Set<String> enErreur = new HashSet<>();
        /** URL pendant la lecture de laquelle l'application s'arrête (fil interrompu). */
        String arretPendant;
        int lectures;

        void recette(String url, String nom, String... lignes) {
            recettes.put(url, new DonneesRecette(Optional.of(nom), Optional.of("4 personnes"), List.of(lignes),
                    Optional.of("PT30M"), Optional.empty(), Optional.empty(),
                    Optional.of(PHOTO)));
        }

        @Override
        public String lire(String url) {
            lectures++;
            if (url.equals(arretPendant)) {
                // comme le vrai lecteur : il rétablit le drapeau d'interruption, puis signale l'échec
                Thread.currentThread().interrupt();
                throw new PageIndisponibleException("lecture interrompue");
            }
            if (enErreur.contains(url)) {
                throw new PageIndisponibleException("HTTP 503");
            }
            return url;
        }

        @Override
        public Optional<DonneesRecette> extraire(String page) {
            return Optional.ofNullable(recettes.get(page));
        }
    }

    static final class Etiqueteur implements EtiqueteurRecette {

        Etiquettes etiquettes = new Etiquettes(OptionalInt.of(3), OptionalInt.of(2), Optional.of("test"));
        final List<RecetteAEtiqueter> recettes = new ArrayList<>();
        boolean indisponible;
        int appels;

        @Override
        public Etiquettes etiqueter(RecetteAEtiqueter recette) {
            appels++;
            recettes.add(recette);
            if (indisponible) {
                throw new EtiquetageIndisponibleException("connexion refusée");
            }
            return etiquettes;
        }
    }

    static final class Imports implements DepotImports {

        final Map<Long, Import> parId = new LinkedHashMap<>();
        private long prochainId = 1;

        @Override
        public Import creer(SiteSource site, Instant debut) {
            Import cree = Import.demarre(prochainId++, site, debut);
            parId.put(cree.id(), cree);
            return cree;
        }

        @Override
        public Optional<Import> trouver(long id) {
            return Optional.ofNullable(parId.get(id));
        }

        @Override
        public boolean existeEnCours(SiteSource site) {
            return parId.values().stream().anyMatch(i -> i.site() == site && i.statut() == StatutImport.EN_COURS);
        }

        @Override
        public List<Import> trouverEnCours() {
            return parId.values().stream().filter(i -> i.statut() == StatutImport.EN_COURS).toList();
        }

        @Override
        public void enregistrer(Import suivi) {
            parId.put(suivi.id(), suivi);
        }

        @Override
        public void supprimerTous() {
            parId.clear();
        }
    }

    static final class Curseurs implements DepotCurseurs {

        final Map<SiteSource, CurseurImport> parSite = new EnumMap<>(SiteSource.class);

        @Override
        public CurseurImport trouver(SiteSource site) {
            return parSite.getOrDefault(site, CurseurImport.depart(site));
        }

        @Override
        public void enregistrer(CurseurImport curseur) {
            parSite.put(curseur.site(), curseur);
        }

        @Override
        public void supprimerTous() {
            parSite.clear();
        }
    }

    /** Retient, à chaque effacement des profils, le nombre de recettes encore au catalogue. */
    static final class Profils implements EffaceurProfils {

        final List<Integer> recettesAuCatalogue = new ArrayList<>();
        private final Catalogue catalogue;

        Profils(Catalogue catalogue) {
            this.catalogue = catalogue;
        }

        @Override
        public void effacerTous() {
            recettesAuCatalogue.add(catalogue.recettesParUrl.size());
        }
    }

    static final class Journal implements JournalImport {

        final Map<String, IssueRecette> issues = new LinkedHashMap<>();
        final List<String> aVerifier = new ArrayList<>();
        final List<RuntimeException> echecs = new ArrayList<>();
        int etiquetagesIndisponibles;

        @Override
        public void recette(long importId, String url, IssueRecette issue, String detail) {
            issues.put(url, issue);
        }

        @Override
        public void aVerifier(long importId, String url, String remarque) {
            aVerifier.add(remarque);
        }

        @Override
        public void etiquetageIndisponible(long importId, String raison) {
            etiquetagesIndisponibles++;
        }

        @Override
        public void importEchoue(long importId, RuntimeException cause) {
            echecs.add(cause);
        }
    }
}
