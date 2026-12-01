package fr.miage.menuswipe.menu.adapter.out.preferences;

import fr.miage.menuswipe.flux.application.port.in.ConsulterPreferencesRecettes;
import fr.miage.menuswipe.menu.application.port.out.PreferencesUtilisateur;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/** Fournit à F2 les préférences réelles par le port public de F1. */
@Component
public class PreferencesDepuisFlux implements PreferencesUtilisateur {

    private final ConsulterPreferencesRecettes flux;

    public PreferencesDepuisFlux(ConsulterPreferencesRecettes flux) {
        this.flux = Objects.requireNonNull(flux);
    }

    @Override
    public List<Long> recettesAimees(long utilisateurId) {
        return flux.trouverRecettesAimees(Long.toString(utilisateurId))
                .stream()
                .map(Long::valueOf)
                .sorted()
                .toList();
    }

    @Override
    public List<Long> recettesJamaisSwipees(long utilisateurId) {
        return flux.trouverRecettesJamaisPresentees(
                        Long.toString(utilisateurId))
                .stream()
                .map(Long::valueOf)
                .sorted()
                .toList();
    }

    @Override
    public Map<Long, Double> utilites(
            long utilisateurId,
            Collection<Long> recettes
    ) {
        Objects.requireNonNull(
                recettes,
                "Les recettes sont obligatoires."
        );

        List<String> identifiants = recettes.stream()
                .distinct()
                .sorted()
                .map(String::valueOf)
                .toList();

        return flux.estimerUtilites(
                        Long.toString(utilisateurId),
                        identifiants)
                .entrySet()
                .stream()
                .collect(Collectors.toUnmodifiableMap(
                        entree -> Long.valueOf(entree.getKey()),
                        Map.Entry::getValue
                ));
    }
}