package fr.miage.menuswipe.menu.application.port.out;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/** Ce que F2 attend de F1 (flux de recettes). */
public interface PreferencesUtilisateur {

    /** Recettes dont la dernière réaction de l'utilisateur est « J'aime ». */
    List<Long> recettesAimees(long utilisateurId);

    /** Recettes jamais présentées à l'utilisateur, même sans réaction. */
    List<Long> recettesJamaisSwipees(long utilisateurId);

    /** Utilité de chaque recette demandée, dans [0 ; 1], sans bonus d'exploration, en un seul appel. */
    Map<Long, Double> utilites(long utilisateurId, Collection<Long> recettes);
}
