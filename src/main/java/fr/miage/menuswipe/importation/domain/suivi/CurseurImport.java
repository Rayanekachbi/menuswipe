package fr.miage.menuswipe.importation.domain.suivi;

import fr.miage.menuswipe.importation.domain.SiteSource;
import java.util.Objects;

/** Rang, dans la liste du site, de la prochaine recette à importer : un nouveau clic reprend là. */
public record CurseurImport(SiteSource site, int prochainRang) {

    public CurseurImport {
        Objects.requireNonNull(site);
        if (prochainRang < 0) {
            throw new IllegalArgumentException("Le rang d'un curseur est positif ou nul.");
        }
    }

    public static CurseurImport depart(SiteSource site) {
        return new CurseurImport(site, 0);
    }

    /** Le curseur ne recule jamais. */
    public CurseurImport avancer(int nombre) {
        if (nombre < 0) {
            throw new IllegalArgumentException("Un curseur ne recule pas.");
        }
        return new CurseurImport(site, Math.addExact(prochainRang, nombre));
    }
}
