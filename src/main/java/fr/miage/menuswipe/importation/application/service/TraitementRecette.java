package fr.miage.menuswipe.importation.application.service;

import fr.miage.menuswipe.catalogue.application.port.in.AlimenterCatalogue;
import fr.miage.menuswipe.catalogue.domain.Etiquettes;
import fr.miage.menuswipe.catalogue.domain.Ingredient;
import fr.miage.menuswipe.catalogue.domain.IngredientDemande;
import fr.miage.menuswipe.catalogue.domain.RecetteAjoutee;
import fr.miage.menuswipe.importation.application.port.out.EtiqueteurRecette;
import fr.miage.menuswipe.importation.application.port.out.ExtracteurRecette;
import fr.miage.menuswipe.importation.application.port.out.JournalImport;
import fr.miage.menuswipe.importation.application.port.out.LecteurPage;
import fr.miage.menuswipe.importation.domain.DonneesRecette;
import fr.miage.menuswipe.importation.domain.LectureRecette;
import fr.miage.menuswipe.importation.domain.PageIndisponibleException;
import fr.miage.menuswipe.importation.domain.RecetteRejeteeException;
import fr.miage.menuswipe.importation.domain.SiteSource;
import fr.miage.menuswipe.importation.domain.assemblage.AssembleurRecette;
import fr.miage.menuswipe.importation.domain.assemblage.DetecteurDoublons;
import fr.miage.menuswipe.importation.domain.assemblage.LigneAssemblee;
import fr.miage.menuswipe.importation.domain.assemblage.RecetteAssemblee;
import fr.miage.menuswipe.importation.domain.etiquetage.EtiquetageIndisponibleException;
import fr.miage.menuswipe.importation.domain.etiquetage.RecetteAEtiqueter;
import fr.miage.menuswipe.importation.domain.rapprochement.Rapprocheur;
import fr.miage.menuswipe.importation.domain.suivi.IssueRecette;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * Traitement des URL d'un import, une par une (F4, étape 2 de l'algorithme).
 *
 * <p>Le rapprocheur et le détecteur de doublons sont construits une fois par import, puis enrichis
 * de chaque recette ajoutée : la deuxième recette qui contient du sel retrouve le sel créé par la première.
 */
final class TraitementRecette {

    /** Après autant d'échecs de suite, le modèle est considéré comme arrêté pour le reste de l'import. */
    static final int ECHECS_ETIQUETAGE_MAX = 3;

    private final AlimenterCatalogue catalogue;
    private final LecteurPage lecteur;
    private final ExtracteurRecette extracteur;
    private final EtiqueteurRecette etiqueteur;
    private final JournalImport journal;
    private final long importId;
    private final SiteSource site;

    private final Rapprocheur rapprocheur;
    private final AssembleurRecette assembleur;
    private final DetecteurDoublons doublons;
    private int echecsEtiquetage;

    TraitementRecette(PortsRecette ports, long importId, SiteSource site) {
        this.catalogue = ports.catalogue();
        this.lecteur = ports.lecteur();
        this.extracteur = ports.extracteur();
        this.etiqueteur = ports.etiqueteur();
        this.journal = ports.journal();
        this.importId = importId;
        this.site = site;
        this.rapprocheur = new Rapprocheur(catalogue.ingredients());
        this.assembleur = new AssembleurRecette(rapprocheur);
        this.doublons = new DetecteurDoublons(catalogue.compositionsRecettesActives());
    }

    /** Une URL qui échoue n'arrête pas l'import : elle est comptée, et on passe à la suivante. */
    IssueRecette traiter(String url) {
        try {
            return importer(url);
        } catch (RecetteRejeteeException e) {
            return noter(url, IssueRecette.REJETEE, e.getMessage());
        } catch (PageIndisponibleException e) {
            return noter(url, IssueRecette.ERREUR, e.getMessage());
        } catch (RuntimeException e) {
            return noter(url, IssueRecette.ERREUR, "enregistrement impossible : " + e.getMessage());
        }
    }

    private IssueRecette importer(String url) {
        if (catalogue.contientUrl(url)) {
            return noter(url, IssueRecette.DOUBLON, "URL déjà importée");
        }
        DonneesRecette donnees = extracteur.extraire(lecteur.lire(url))
                .orElseThrow(() -> new RecetteRejeteeException("pas de recette JSON-LD dans la page"));
        RecetteAssemblee recette = assembleur.assembler(LectureRecette.lire(url, donnees));
        recette.aVerifier().forEach(remarque -> journal.aVerifier(importId, url, remarque));

        Optional<Set<Long>> ingredients = recette.ingredientsSiTousExistants();
        if (ingredients.isPresent() && doublons.estDoublon(recette.recette().nom(), ingredients.get())) {
            return noter(url, IssueRecette.DOUBLON, "même nom et mêmes ingrédients qu'une recette existante");
        }

        RecetteAjoutee ajoutee = catalogue.ajouter(recette.versNouvelleRecette(site.libelle(), etiqueter(recette)));
        retenir(recette, ajoutee);
        return noter(url, IssueRecette.IMPORTEE, "recette " + ajoutee.recetteId() + ", "
                + ajoutee.ingredientsCrees().size() + " ingrédient(s) créé(s)");
    }

    private Etiquettes etiqueter(RecetteAssemblee recette) {
        if (echecsEtiquetage >= ECHECS_ETIQUETAGE_MAX) {
            return Etiquettes.inconnues();
        }
        try {
            Etiquettes etiquettes = etiqueteur.etiqueter(
                    new RecetteAEtiqueter(recette.recette().nom(), recette.nomsIngredients()));
            echecsEtiquetage = 0;
            return etiquettes;
        } catch (EtiquetageIndisponibleException e) {
            echecsEtiquetage++;
            journal.etiquetageIndisponible(importId, e.getMessage());
            return Etiquettes.inconnues();
        }
    }

    /** Les recettes suivantes du même import retrouvent les ingrédients créés et repèrent ce doublon. */
    private void retenir(RecetteAssemblee recette, RecetteAjoutee ajoutee) {
        Set<Long> ingredients = new HashSet<>();
        for (LigneAssemblee ligne : recette.lignes()) {
            if (ligne.ingredient() instanceof IngredientDemande.Existant existant) {
                ingredients.add(existant.id());
            }
        }
        for (Ingredient cree : ajoutee.ingredientsCrees()) {
            rapprocheur.ajouter(cree);
            ingredients.add(cree.id());
        }
        doublons.ajouter(recette.recette().nom(), ingredients);
    }

    private IssueRecette noter(String url, IssueRecette issue, String detail) {
        journal.recette(importId, url, issue, detail);
        return issue;
    }
}
