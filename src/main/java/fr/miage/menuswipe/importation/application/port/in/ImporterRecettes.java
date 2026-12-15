package fr.miage.menuswipe.importation.application.port.in;

import fr.miage.menuswipe.importation.domain.SiteSource;
import fr.miage.menuswipe.importation.domain.suivi.Import;

/** Lancer l'import des prochaines recettes d'un site (F4). */
public interface ImporterRecettes {

    /**
     * Crée l'import et le déroule en arrière-plan : la réponse n'attend pas la fin.
     *
     * @throws fr.miage.menuswipe.importation.domain.suivi.ImportDejaEnCoursException si un import de ce site
     *         n'est pas fini
     */
    Import lancer(SiteSource site);
}
