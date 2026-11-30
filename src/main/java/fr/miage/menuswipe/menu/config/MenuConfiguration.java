package fr.miage.menuswipe.menu.config;

import fr.miage.menuswipe.catalogue.application.port.in.ConsulterCatalogue;
import fr.miage.menuswipe.menu.application.port.out.MenuRepository;
import fr.miage.menuswipe.menu.application.port.out.PreferencesUtilisateur;
import fr.miage.menuswipe.menu.application.service.GenerationMenuService;
import fr.miage.menuswipe.menu.application.service.MenuService;
import fr.miage.menuswipe.menu.domain.ComposeurBranchAndBound;
import fr.miage.menuswipe.menu.domain.ComposeurMenu;
import fr.miage.menuswipe.utilisateur.application.port.in.ConsulterUtilisateurs;
import java.time.Clock;
import java.util.Random;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class MenuConfiguration {

    @Bean
    ComposeurMenu composeurMenu() {
        return new ComposeurBranchAndBound();
    }

    /** java.util.Random est sûr entre plusieurs requêtes simultanées, contrairement à d'autres générateurs. */
    @Bean
    GenerationMenuService generationMenuService(ConsulterUtilisateurs utilisateurs, ConsulterCatalogue catalogue,
                                                PreferencesUtilisateur preferences, ComposeurMenu composeur,
                                                @Value("${menu.penalite-restes}") double penaliteRestes) {
        return new GenerationMenuService(utilisateurs, catalogue, preferences, composeur, penaliteRestes,
                new Random());
    }

    @Bean
    MenuService menuService(ConsulterUtilisateurs utilisateurs, ConsulterCatalogue catalogue, MenuRepository menus) {
        return new MenuService(utilisateurs, catalogue, menus, Clock.systemUTC());
    }
}
