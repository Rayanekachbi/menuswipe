package fr.miage.menuswipe.catalogue.config;

import fr.miage.menuswipe.catalogue.application.port.in.AlimenterCatalogue;
import fr.miage.menuswipe.catalogue.application.port.in.ConsulterCatalogue;
import fr.miage.menuswipe.catalogue.application.port.out.CatalogueEcriture;
import fr.miage.menuswipe.catalogue.application.port.out.CatalogueRepository;
import fr.miage.menuswipe.catalogue.application.service.AlimentationCatalogueService;
import fr.miage.menuswipe.catalogue.application.service.CatalogueService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class CatalogueConfiguration {

    @Bean
    ConsulterCatalogue consulterCatalogue(CatalogueRepository catalogue) {
        return new CatalogueService(catalogue);
    }

    @Bean
    AlimenterCatalogue alimenterCatalogue(CatalogueEcriture catalogue) {
        return new AlimentationCatalogueService(catalogue);
    }
}
