package fr.miage.menuswipe.importation.application.port.out;

import fr.miage.menuswipe.importation.domain.SiteSource;
import fr.miage.menuswipe.importation.domain.suivi.Import;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface DepotImports {

    /** Enregistre un nouvel import en cours, et lui attribue son identifiant. */
    Import creer(SiteSource site, Instant debut);

    Optional<Import> trouver(long id);

    boolean existeEnCours(SiteSource site);

    List<Import> trouverEnCours();

    /** Met à jour le statut, la fin et les compteurs d'un import existant. */
    void enregistrer(Import suivi);

    /** Efface l'historique de tous les imports. */
    void supprimerTous();
}
