package fr.miage.menuswipe.menu.application.service;

import static fr.miage.menuswipe.menu.domain.ExempleFiche.CARBONARA;
import static fr.miage.menuswipe.menu.domain.ExempleFiche.CURRY;
import static fr.miage.menuswipe.menu.domain.ExempleFiche.GRATIN;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.miage.menuswipe.catalogue.domain.Recette;
import fr.miage.menuswipe.menu.application.port.in.ResultatEnregistrement;
import fr.miage.menuswipe.menu.application.service.FauxAdaptateurs.FauxCatalogue;
import fr.miage.menuswipe.menu.application.service.FauxAdaptateurs.FauxMenus;
import fr.miage.menuswipe.menu.application.service.FauxAdaptateurs.FauxUtilisateurs;
import fr.miage.menuswipe.menu.domain.LigneCourses;
import fr.miage.menuswipe.menu.domain.ListeCourses;
import fr.miage.menuswipe.menu.domain.Menu;
import fr.miage.menuswipe.menu.domain.MenuIntrouvableException;
import fr.miage.menuswipe.menu.domain.RecettesInconnuesException;
import fr.miage.menuswipe.menu.domain.RegleMenuEnfreinteException;
import fr.miage.menuswipe.menu.domain.UtilisateurInconnuException;
import fr.miage.menuswipe.utilisateur.domain.Utilisateur;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;

class MenuServiceTest {

    private static final long UTILISATEUR = 1;
    private static final long INCONNU = 99;
    private static final Instant MAINTENANT = Instant.parse("2026-11-30T12:00:00Z");

    private final FauxUtilisateurs utilisateurs = new FauxUtilisateurs().avec(new Utilisateur(UTILISATEUR, "Démo", 2));
    private final FauxCatalogue catalogue = new FauxCatalogue()
            .avec(List.of(CARBONARA.recette(), CURRY.recette(), GRATIN.recette()));
    private final FauxMenus menus = new FauxMenus();
    private final MenuService service = new MenuService(utilisateurs, catalogue, menus,
            Clock.fixed(MAINTENANT, ZoneOffset.UTC));

    @Test
    void premiereValidationCreeLeMenu() {
        ResultatEnregistrement resultat = service.enregistrer(UTILISATEUR, List.of(1L, 3L), 4);

        assertThat(resultat.cree()).isTrue();
        assertThat(menus.trouver(UTILISATEUR)).contains(new Menu(List.of(1L, 3L), 4, MAINTENANT));
    }

    @Test
    void uneNouvelleValidationRemplaceLeMenu() {
        service.enregistrer(UTILISATEUR, List.of(1L, 3L), 4);

        ResultatEnregistrement resultat = service.enregistrer(UTILISATEUR, List.of(2L), 1);

        assertThat(resultat.cree()).isFalse();
        assertThat(menus.trouver(UTILISATEUR).orElseThrow().recettes()).containsExactly(2L);
    }

    @Test
    void desRecettesInconnuesEmpechentLEnregistrement() {
        assertThatThrownBy(() -> service.enregistrer(UTILISATEUR, List.of(1L, 98L, 99L), 2))
                .isInstanceOfSatisfying(RecettesInconnuesException.class,
                        e -> assertThat(e.identifiants()).containsExactly(98L, 99L));
        assertThat(menus.nombreEnregistrements()).isZero();
    }

    @Test
    void laRegleDeRepetitionEstVerifieeAvantDEnregistrer() {
        assertThatThrownBy(() -> service.enregistrer(UTILISATEUR, List.of(1L, 1L, 2L), 2))
                .isInstanceOf(RegleMenuEnfreinteException.class);
        assertThat(menus.nombreEnregistrements()).isZero();
    }

    @Test
    void utilisateurInconnuRefusePartout() {
        assertThatThrownBy(() -> service.enregistrer(INCONNU, List.of(1L), 2))
                .isInstanceOf(UtilisateurInconnuException.class);
        assertThatThrownBy(() -> service.menu(INCONNU)).isInstanceOf(UtilisateurInconnuException.class);
        assertThatThrownBy(() -> service.listeCourses(INCONNU)).isInstanceOf(UtilisateurInconnuException.class);
    }

    @Test
    void pasDeMenuValideAucunMenuNiListeDeCourses() {
        assertThatThrownBy(() -> service.menu(UTILISATEUR)).isInstanceOf(MenuIntrouvableException.class);
        assertThatThrownBy(() -> service.listeCourses(UTILISATEUR)).isInstanceOf(MenuIntrouvableException.class);
    }

    @Test
    void leMenuGardeLOrdreDesRepasEtSesDoublons() {
        service.enregistrer(UTILISATEUR, List.of(3L, 1L, 3L, 2L), 2);

        assertThat(service.menu(UTILISATEUR).repas()).extracting(Recette::id).containsExactly(3L, 1L, 3L, 2L);
    }

    @Test
    void laListeDeCoursesEstCalculeeAPartirDuMenuEnregistre() {
        service.enregistrer(UTILISATEUR, List.of(CARBONARA.id(), GRATIN.id()), 4);

        LigneCourses pates = ligne(service.listeCourses(UTILISATEUR), "Pâtes");

        assertThat(pates.quantite()).isEqualTo(800);
        assertThat(pates.nombrePaquets()).hasValue(2);
    }

    @Test
    void modifierLeProfilNeChangePasLaListeDeCoursesDUnMenuExistant() {
        service.enregistrer(UTILISATEUR, List.of(CARBONARA.id(), GRATIN.id()), 4);

        utilisateurs.avec(new Utilisateur(UTILISATEUR, "Démo", 6));
        ListeCourses liste = service.listeCourses(UTILISATEUR);

        assertThat(liste.nombrePersonnes()).isEqualTo(4);
        assertThat(ligne(liste, "Pâtes").quantite()).isEqualTo(800);
    }

    @Test
    void supprimerLeMenuLeRendIntrouvable() {
        service.enregistrer(UTILISATEUR, List.of(1L, 3L), 4);

        service.supprimer(UTILISATEUR);

        assertThat(menus.trouver(UTILISATEUR)).isEmpty();
        assertThatThrownBy(() -> service.menu(UTILISATEUR)).isInstanceOf(MenuIntrouvableException.class);
    }

    @Test
    void supprimerSansMenuNeChangeRienEtUnUtilisateurInconnuEstRefuse() {
        service.supprimer(UTILISATEUR);

        assertThat(menus.trouver(UTILISATEUR)).isEmpty();
        assertThatThrownBy(() -> service.supprimer(INCONNU)).isInstanceOf(UtilisateurInconnuException.class);
    }

    @Test
    void supprimerTousEnleveLesMenusDeTousLesUtilisateurs() {
        utilisateurs.avec(new Utilisateur(2, "Autre", 1));
        service.enregistrer(UTILISATEUR, List.of(1L), 2);
        service.enregistrer(2, List.of(3L), 1);

        service.supprimerTous();

        assertThat(menus.trouver(UTILISATEUR)).isEmpty();
        assertThat(menus.trouver(2)).isEmpty();
    }

    private static LigneCourses ligne(ListeCourses liste, String nomIngredient) {
        return liste.lignes().stream().filter(l -> l.ingredient().nom().equals(nomIngredient)).findFirst()
                .orElseThrow();
    }
}
