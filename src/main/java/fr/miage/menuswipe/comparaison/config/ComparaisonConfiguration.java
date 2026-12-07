package fr.miage.menuswipe.comparaison.config;

import fr.miage.menuswipe.catalogue.application.port.in.ConsulterCatalogue;
import fr.miage.menuswipe.comparaison.application.port.in.ConsulterComparaisons;
import fr.miage.menuswipe.comparaison.application.port.out.LireReferencesEnvironnementales;
import fr.miage.menuswipe.comparaison.application.service.ServiceComparaison;
import fr.miage.menuswipe.flux.application.port.in.ConsulterPreferencesRecettes;
import fr.miage.menuswipe.utilisateur.application.port.in.ConsulterUtilisateurs;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class ComparaisonConfiguration {

    @Bean
    ConsulterComparaisons consulterComparaisons(
            ConsulterUtilisateurs utilisateurs,
            ConsulterPreferencesRecettes preferences,
            ConsulterCatalogue catalogue,
            LireReferencesEnvironnementales references) {

        return new ServiceComparaison(
                utilisateurs,
                preferences,
                catalogue,
                references,
                Clock.systemUTC());
    }
}