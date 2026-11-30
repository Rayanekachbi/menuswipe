package fr.miage.menuswipe.menu.adapter.out.preferences;

import fr.miage.menuswipe.catalogue.application.port.in.ConsulterCatalogue;
import fr.miage.menuswipe.menu.application.port.out.PreferencesUtilisateur;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Adaptateur PROVISOIRE, en attendant les ports de F1 : il simule des préférences à partir du catalogue,
 * pour que F2 se développe et se démontre seule. À supprimer quand l'adaptateur vers F1 existera.
 *
 * <ul>
 *   <li>recettes aimées : toutes, sauf les {@value #NOMBRE_RECETTES_JAMAIS_SWIPEES} dernières ;</li>
 *   <li>recettes jamais swipées : ces dernières, pour les repas aventure ;</li>
 *   <li>utilité : valeur pseudo-aléatoire déterministe, tirée d'une graine égale à l'identifiant de la recette.</li>
 * </ul>
 */
@Component
class PreferencesProvisoires implements PreferencesUtilisateur {

    static final int NOMBRE_RECETTES_JAMAIS_SWIPEES = 8;

    private final ConsulterCatalogue catalogue;

    PreferencesProvisoires(ConsulterCatalogue catalogue) {
        this.catalogue = catalogue;
    }

    @Override
    public List<Long> recettesAimees(long utilisateurId) {
        List<Long> recettes = catalogue.identifiantsRecettes();
        return recettes.subList(0, Math.max(0, recettes.size() - NOMBRE_RECETTES_JAMAIS_SWIPEES));
    }

    @Override
    public List<Long> recettesJamaisSwipees(long utilisateurId) {
        List<Long> recettes = catalogue.identifiantsRecettes();
        return recettes.subList(Math.max(0, recettes.size() - NOMBRE_RECETTES_JAMAIS_SWIPEES), recettes.size());
    }

    @Override
    public Map<Long, Double> utilites(long utilisateurId, Collection<Long> recettes) {
        return recettes.stream().distinct()
                .collect(Collectors.toMap(Function.identity(), id -> new SplittableRandom(id).nextDouble()));
    }
}
