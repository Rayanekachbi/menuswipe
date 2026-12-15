package fr.miage.menuswipe.importation.config;

import fr.miage.menuswipe.catalogue.application.port.in.AlimenterCatalogue;
import fr.miage.menuswipe.flux.application.port.in.ReinitialiserPreferences;
import fr.miage.menuswipe.importation.adapter.out.execution.ExecuteurImportsMonoFil;
import fr.miage.menuswipe.importation.adapter.out.journal.JournalImportSlf4j;
import fr.miage.menuswipe.importation.adapter.out.laya.EtiqueteurLaya;
import fr.miage.menuswipe.importation.adapter.out.profils.EffaceurProfilsFluxEtMenu;
import fr.miage.menuswipe.importation.adapter.out.site.ExtracteurJsonLd;
import fr.miage.menuswipe.importation.adapter.out.site.LecteurPageHttp;
import fr.miage.menuswipe.importation.adapter.out.site.ListeurCuisineAz;
import fr.miage.menuswipe.importation.adapter.out.site.ListeurMarmiton;
import fr.miage.menuswipe.importation.adapter.out.site.ListeurSeptCentCinquanteG;
import fr.miage.menuswipe.importation.application.port.out.DepotCurseurs;
import fr.miage.menuswipe.importation.application.port.out.DepotImports;
import fr.miage.menuswipe.importation.application.port.out.EffaceurProfils;
import fr.miage.menuswipe.importation.application.port.out.EtiqueteurRecette;
import fr.miage.menuswipe.importation.application.port.out.ExecuteurImports;
import fr.miage.menuswipe.importation.application.port.out.ExtracteurRecette;
import fr.miage.menuswipe.importation.application.port.out.JournalImport;
import fr.miage.menuswipe.importation.application.port.out.LecteurPage;
import fr.miage.menuswipe.importation.application.port.out.ListeurRecettes;
import fr.miage.menuswipe.importation.application.service.PortsRecette;
import fr.miage.menuswipe.importation.application.service.ServiceImportRecettes;
import fr.miage.menuswipe.importation.domain.etiquetage.ReglesEtiquetage;
import fr.miage.menuswipe.menu.application.port.in.SupprimerMenu;
import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Assemblage de F4 : les adaptateurs des sites, de Laya et de la base, branchés sur le service d'import. */
@Configuration(proxyBeanMethods = false)
public class ImportationConfiguration {

    @Bean
    LecteurPage lecteurPage(@Value("${importation.agent}") String agent,
                            @Value("${importation.pause}") Duration pause,
                            @Value("${importation.delai-reponse}") Duration delaiReponse) {
        return new LecteurPageHttp(agent, pause, delaiReponse, Clock.systemUTC());
    }

    @Bean
    ListeurRecettes listeurMarmiton(LecteurPage lecteur) {
        return new ListeurMarmiton(lecteur);
    }

    @Bean
    ListeurRecettes listeurSeptCentCinquanteG(LecteurPage lecteur) {
        return new ListeurSeptCentCinquanteG(lecteur);
    }

    @Bean
    ListeurRecettes listeurCuisineAz(LecteurPage lecteur) {
        return new ListeurCuisineAz(lecteur);
    }

    @Bean
    ExtracteurRecette extracteurRecette() {
        return new ExtracteurJsonLd();
    }

    /**
     * Stratégie d'étiquetage : « regles » (par défaut) applique les règles du domaine sur les ingrédients,
     * « laya » interroge le modèle Laya (service Docker du profil « laya »).
     */
    @Bean
    EtiqueteurRecette etiqueteurRecette(@Value("${etiquetage.methode}") String methode,
                                        @Value("${laya.url}") URI url,
                                        @Value("${laya.cle:}") String cle,
                                        @Value("${laya.modele}") String modele,
                                        @Value("${laya.confiance-min}") double confianceMin,
                                        @Value("${laya.delai-reponse}") Duration delaiReponse) {
        return switch (methode.strip().toLowerCase(Locale.ROOT)) {
            case "regles" -> ReglesEtiquetage::etiqueter;
            case "laya" -> new EtiqueteurLaya(url, Optional.of(cle), modele, confianceMin, delaiReponse);
            default -> throw new IllegalArgumentException(
                    "etiquetage.methode vaut « regles » ou « laya », pas « " + methode + " »");
        };
    }

    @Bean
    JournalImport journalImport() {
        return new JournalImportSlf4j();
    }

    @Bean
    EffaceurProfils effaceurProfils(ReinitialiserPreferences preferences, SupprimerMenu menus) {
        return new EffaceurProfilsFluxEtMenu(preferences, menus);
    }

    /** Spring appelle close() à l'arrêt : l'import en cours est interrompu sans avancer son curseur. */
    @Bean
    ExecuteurImports executeurImports() {
        return new ExecuteurImportsMonoFil();
    }

    @Bean
    ServiceImportRecettes serviceImportRecettes(List<ListeurRecettes> listeurs, AlimenterCatalogue catalogue,
                                                LecteurPage lecteur, ExtracteurRecette extracteur,
                                                EtiqueteurRecette etiqueteur, JournalImport journal,
                                                DepotImports imports, DepotCurseurs curseurs,
                                                EffaceurProfils profils, ExecuteurImports executeur,
                                                @Value("${importation.taille-lot}") int tailleLot) {
        // précision à la milliseconde : l'instant relu en base est identique à celui en mémoire
        return new ServiceImportRecettes(listeurs, new PortsRecette(catalogue, lecteur, extracteur, etiqueteur, journal),
                imports, curseurs, profils, executeur, Clock.tickMillis(ZoneOffset.UTC), tailleLot);
    }

    /** Un import resté EN_COURS a été coupé par l'arrêt précédent : il est marqué échoué au démarrage. */
    @Bean
    ApplicationRunner interruptionImportsAuDemarrage(ServiceImportRecettes service) {
        return arguments -> service.interrompreImportsEnCours();
    }
}
