package fr.miage.menuswipe.flux.config;

import fr.miage.menuswipe.catalogue.application.port.in.ConsulterCatalogueFlux;
import fr.miage.menuswipe.flux.adapter.out.catalogue.CatalogueRecettesCommun;
import fr.miage.menuswipe.flux.adapter.out.persistence.FormatPersistanceFlux;
import fr.miage.menuswipe.flux.adapter.out.utilisateur.LecteurUtilisateursCommun;
import fr.miage.menuswipe.flux.application.port.in.*;
import fr.miage.menuswipe.flux.application.port.out.*;
import fr.miage.menuswipe.flux.application.service.*;
import fr.miage.menuswipe.utilisateur.application.port.in.ConsulterUtilisateurs;
import java.time.Clock;
import java.time.Duration;
import java.time.ZoneOffset;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class FluxConfiguration {

    @Bean
    LecteurUtilisateurs lecteurUtilisateursFlux(
            ConsulterUtilisateurs utilisateurs
    ) {
        return new LecteurUtilisateursCommun(utilisateurs);
    }

    @Bean
    CatalogueRecettes catalogueRecettesFlux(
            ConsulterCatalogueFlux catalogue
    ) {
        return new CatalogueRecettesCommun(catalogue);
    }

    @Bean
    Clock horlogeFlux() {
        // Précision conservée à l'identique lors de l'enregistrement en base.
        return Clock.tickMillis(ZoneOffset.UTC);
    }

    @Bean
    ParametresFlux parametresFlux(
            FormatPersistanceFlux format,
            @Value("${flux.lambda:1.0}") double lambda,
            @Value("${flux.alpha:1.0}") double alpha,
            @Value("${flux.delai-exclusion-jours:3}") long jours
    ) {
        return new ParametresFlux(
                format.versionDictionnaire(),
                lambda,
                alpha,
                Duration.ofDays(jours)
        );
    }

    @Bean
    ProposerRecette proposerRecette(
            LecteurUtilisateurs utilisateurs,
            CatalogueRecettes catalogue,
            DepotPropositions propositions,
            DepotReactions reactions,
            DepotEtatsApprentissage etats,
            GenerateurIdentifiantsPropositions identifiants,
            @Qualifier("horlogeFlux") Clock horloge,
            ParametresFlux parametres
    ) {
        return new ServicePropositionRecette(
                utilisateurs,
                catalogue,
                propositions,
                reactions,
                etats,
                identifiants,
                horloge,
                parametres
        );
    }

    @Bean
    EnregistrerReaction enregistrerReaction(
            LecteurUtilisateurs utilisateurs,
            DepotPropositions propositions,
            DepotReactions reactions,
            DepotEtatsApprentissage etats,
            TransactionsFlux transactions,
            @Qualifier("horlogeFlux") Clock horloge,
            ParametresFlux parametres
    ) {
        return new ServiceEnregistrementReaction(
                utilisateurs,
                propositions,
                reactions,
                etats,
                transactions,
                horloge,
                parametres
        );
    }

    @Bean
    ReinitialiserPreferences reinitialiserPreferences(
            LecteurUtilisateurs utilisateurs,
            EffaceurPreferences effaceur,
            TransactionsFlux transactions
    ) {
        return new ServiceReinitialisationPreferences(utilisateurs, effaceur, transactions);
    }

    @Bean
    ConsulterPreferencesRecettes consulterPreferencesRecettes(
            LecteurUtilisateurs utilisateurs,
            CatalogueRecettes catalogue,
            DepotPropositions propositions,
            DepotReactions reactions,
            DepotEtatsApprentissage etats,
            ParametresFlux parametres
    ) {
        return new ServiceConsultationPreferences(
                utilisateurs,
                catalogue,
                propositions,
                reactions,
                etats,
                parametres.versionCaracteristiques(),
                parametres.lambda()
        );
    }
}