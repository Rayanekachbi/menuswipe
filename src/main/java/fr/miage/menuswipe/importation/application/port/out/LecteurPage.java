package fr.miage.menuswipe.importation.application.port.out;

/** Téléchargement d'une page web, poli : pause entre deux requêtes au même site, respect du robots.txt. */
public interface LecteurPage {

    /** @throws fr.miage.menuswipe.importation.domain.PageIndisponibleException si la page ne peut pas être lue */
    String lire(String url);
}
