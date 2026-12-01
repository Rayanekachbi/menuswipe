package fr.miage.menuswipe.flux.config;

import fr.miage.menuswipe.flux.application.port.in.ConsulterPropositionRecette;
import fr.miage.menuswipe.flux.application.port.out.DepotPropositions;
import fr.miage.menuswipe.flux.application.port.out.LecteurUtilisateurs;
import fr.miage.menuswipe.flux.application.service.ServiceConsultationPropositionRecette;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class FluxLectureConfiguration {

    @Bean
    ConsulterPropositionRecette consulterPropositionRecette(
            LecteurUtilisateurs utilisateurs,
            DepotPropositions propositions
    ) {
        return new ServiceConsultationPropositionRecette(
                utilisateurs,
                propositions
        );
    }
}