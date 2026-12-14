package fr.miage.menuswipe.importation.application.service;

import fr.miage.menuswipe.importation.application.port.in.ConsulterImport;
import fr.miage.menuswipe.importation.application.port.in.ImporterRecettes;
import fr.miage.menuswipe.importation.application.port.in.SupprimerRecettesImportees;
import fr.miage.menuswipe.importation.application.port.out.DepotCurseurs;
import fr.miage.menuswipe.importation.application.port.out.DepotImports;
import fr.miage.menuswipe.importation.application.port.out.EffaceurProfils;
import fr.miage.menuswipe.importation.application.port.out.ExecuteurImports;
import fr.miage.menuswipe.importation.application.port.out.ListeurRecettes;
import fr.miage.menuswipe.importation.domain.SiteSource;
import fr.miage.menuswipe.importation.domain.suivi.CurseurImport;
import fr.miage.menuswipe.importation.domain.suivi.Import;
import fr.miage.menuswipe.importation.domain.suivi.ImportDejaEnCoursException;
import fr.miage.menuswipe.importation.domain.suivi.ImportIntrouvableException;
import fr.miage.menuswipe.importation.domain.suivi.IssueRecette;
import java.time.Clock;
import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Import des recettes d'un site (F4, étape 1 de l'algorithme) : lister les {@code tailleLot} recettes
 * qui suivent le curseur du site, traiter chaque URL, puis avancer le curseur.
 */
public final class ServiceImportRecettes implements ImporterRecettes, ConsulterImport, SupprimerRecettesImportees {

    private final Map<SiteSource, ListeurRecettes> listeurs = new EnumMap<>(SiteSource.class);
    private final PortsRecette ports;
    private final DepotImports imports;
    private final DepotCurseurs curseurs;
    private final EffaceurProfils profils;
    private final ExecuteurImports executeur;
    private final Clock horloge;
    private final int tailleLot;
    // le test « déjà en cours » et la création doivent être atomiques, sinon deux clics créent deux imports
    private final Object verrou = new Object();

    public ServiceImportRecettes(List<ListeurRecettes> listeurs, PortsRecette ports,
                                 DepotImports imports, DepotCurseurs curseurs, EffaceurProfils profils,
                                 ExecuteurImports executeur, Clock horloge, int tailleLot) {
        listeurs.forEach(listeur -> this.listeurs.put(listeur.site(), listeur));
        this.ports = Objects.requireNonNull(ports);
        this.imports = Objects.requireNonNull(imports);
        this.curseurs = Objects.requireNonNull(curseurs);
        this.profils = Objects.requireNonNull(profils);
        this.executeur = Objects.requireNonNull(executeur);
        this.horloge = Objects.requireNonNull(horloge);
        if (tailleLot <= 0) {
            throw new IllegalArgumentException("La taille d'un lot d'import doit être strictement positive.");
        }
        this.tailleLot = tailleLot;
    }

    @Override
    public Import lancer(SiteSource site) {
        Objects.requireNonNull(site, "Le site est obligatoire.");
        ListeurRecettes listeur = listeurs.get(site);
        if (listeur == null) {
            throw new IllegalArgumentException("Aucun listing n'est configuré pour " + site.libelle() + ".");
        }
        Import cree;
        synchronized (verrou) {
            if (imports.existeEnCours(site)) {
                throw new ImportDejaEnCoursException(site);
            }
            cree = imports.creer(site, horloge.instant());
        }
        executeur.executer(() -> derouler(cree, listeur));
        return cree;
    }

    @Override
    public Import consulter(long id) {
        return imports.trouver(id).orElseThrow(() -> new ImportIntrouvableException(id));
    }

    /**
     * Sous le verrou de {@link #lancer} : aucun import ne démarre pendant la suppression. Chaque étape laisse la
     * base cohérente si la suivante échoue, et un nouvel appel finit le travail.
     */
    @Override
    public void supprimer() {
        synchronized (verrou) {
            List<Import> enCours = imports.trouverEnCours();
            if (!enCours.isEmpty()) {
                throw new ImportDejaEnCoursException(enCours.getFirst().site());
            }
            // propositions, réactions et repas désignent les recettes : ils partent avant elles
            profils.effacerTous();
            // curseurs remis à zéro avant le retrait : s'il échoue, l'import suivant compte ces recettes en doublons
            curseurs.supprimerTous();
            imports.supprimerTous();
            ports.catalogue().retirerRecettesImportees();
        }
    }

    /** Au démarrage : un import resté en cours a été interrompu par l'arrêt de l'application. */
    public void interrompreImportsEnCours() {
        for (Import enCours : imports.trouverEnCours()) {
            imports.enregistrer(enCours.echoue(finAuPlusTot(enCours)));
        }
    }

    private void derouler(Import demarre, ListeurRecettes listeur) {
        Import courant = demarre;
        try {
            CurseurImport curseur = curseurs.trouver(demarre.site());
            List<String> urls = listeur.lister(curseur.prochainRang(), tailleLot);
            TraitementRecette traitement = new TraitementRecette(ports, demarre.id(), demarre.site());
            for (String url : urls) {
                arreterSiInterrompu();
                IssueRecette issue = traitement.traiter(url);
                courant = courant.avecRapport(courant.rapport().avec(issue));
                imports.enregistrer(courant);
            }
            arreterSiInterrompu();
            // le curseur n'avance qu'après le lot : interrompu, l'import reprendra ces URL, comptées en doublons
            curseurs.enregistrer(curseur.avancer(urls.size()));
            courant = courant.termine(finAuPlusTot(courant));
        } catch (RuntimeException e) {
            ports.journal().importEchoue(demarre.id(), e);
            courant = courant.echoue(finAuPlusTot(courant));
        }
        imports.enregistrer(courant);
    }

    /**
     * À l'arrêt de l'application, le fil de l'import est interrompu : les pages suivantes échoueraient
     * toutes, et le curseur passerait au-delà de recettes jamais lues. On s'arrête donc sans l'avancer.
     */
    private static void arreterSiInterrompu() {
        if (Thread.currentThread().isInterrupted()) {
            throw new IllegalStateException("import interrompu par l'arrêt de l'application");
        }
    }

    /** L'horloge peut reculer (synchronisation) : la fin ne doit jamais précéder le début. */
    private Instant finAuPlusTot(Import suivi) {
        Instant maintenant = horloge.instant();
        return maintenant.isBefore(suivi.debut()) ? suivi.debut() : maintenant;
    }
}
