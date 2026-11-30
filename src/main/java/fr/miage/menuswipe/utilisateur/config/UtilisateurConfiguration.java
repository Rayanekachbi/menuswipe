package fr.miage.menuswipe.utilisateur.config;

import fr.miage.menuswipe.utilisateur.application.port.in.ConsulterUtilisateurs;
import fr.miage.menuswipe.utilisateur.application.port.out.UtilisateurRepository;
import fr.miage.menuswipe.utilisateur.application.service.UtilisateurService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class UtilisateurConfiguration {

    @Bean
    ConsulterUtilisateurs consulterUtilisateurs(UtilisateurRepository utilisateurs) {
        return new UtilisateurService(utilisateurs);
    }
}
