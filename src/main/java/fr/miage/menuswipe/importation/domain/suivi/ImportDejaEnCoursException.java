package fr.miage.menuswipe.importation.domain.suivi;

import fr.miage.menuswipe.importation.domain.SiteSource;

/** Un seul import à la fois par site : deux imports reprendraient au même rang. */
public class ImportDejaEnCoursException extends RuntimeException {

    public ImportDejaEnCoursException(SiteSource site) {
        super("Un import de " + site.libelle() + " est déjà en cours.");
    }
}
