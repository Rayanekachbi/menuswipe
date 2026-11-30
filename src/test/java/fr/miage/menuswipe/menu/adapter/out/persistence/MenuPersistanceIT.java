package fr.miage.menuswipe.menu.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.miage.menuswipe.menu.domain.Menu;
import jakarta.persistence.PersistenceException;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

/** Persistance du menu sur le vrai schéma Flyway (H2 en mode PostgreSQL), contraintes de la BD comprises. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(MenuPersistance.class)
class MenuPersistanceIT {

    private static final long UTILISATEUR = 1001;
    private static final long CARBONARA = 2001;
    private static final long GRATIN = 2002;
    private static final long CURRY = 2003;
    private static final long RECETTE_INEXISTANTE = 9999;
    private static final Instant VALIDE_LE = Instant.parse("2026-11-30T12:00:00Z");

    @Autowired
    private MenuPersistance persistance;

    @Autowired
    private TestEntityManager entites;

    @BeforeEach
    void socleCommun() {
        sql("insert into utilisateur (id, nom, nb_personnes) values (" + UTILISATEUR + ", 'Test', 2)");
        for (long recette : List.of(CARBONARA, GRATIN, CURRY)) {
            sql("insert into recette (id, nom, portions, source) values (" + recette + ", 'R" + recette + "', 4, 'TEST')");
        }
    }

    @Test
    void sansMenuValideRienNEstTrouve() {
        assertThat(persistance.trouver(UTILISATEUR)).isEmpty();
    }

    @Test
    void unMenuEnregistreSeRelitALIdentiqueAvecSesDoublonsDansLOrdre() {
        Menu menu = new Menu(List.of(GRATIN, CARBONARA, GRATIN, CURRY), 4, VALIDE_LE);

        boolean remplace = persistance.enregistrer(UTILISATEUR, menu);
        relireDepuisLaBase();

        assertThat(remplace).isFalse();
        assertThat(persistance.trouver(UTILISATEUR)).contains(menu);
    }

    /** Le piège de l'unicité : remplacer un menu ne doit ni échouer ni laisser d'anciens repas. */
    @Test
    void uneNouvelleValidationRemplaceLeMenuEtSesRepas() {
        persistance.enregistrer(UTILISATEUR, new Menu(List.of(CARBONARA, GRATIN), 4, VALIDE_LE));
        relireDepuisLaBase();

        Menu nouveau = new Menu(List.of(CURRY), 1, VALIDE_LE.plusSeconds(60));
        boolean remplace = persistance.enregistrer(UTILISATEUR, nouveau);
        relireDepuisLaBase();

        assertThat(remplace).isTrue();
        assertThat(persistance.trouver(UTILISATEUR)).contains(nouveau);
        assertThat(compter("select count(*) from menu where utilisateur_id = " + UTILISATEUR)).isEqualTo(1);
        assertThat(compter("select count(*) from repas")).isEqualTo(1);
    }

    /** Le service vérifie les recettes avant d'enregistrer ; la clé étrangère est le dernier rempart. */
    @Test
    void laBaseRefuseUnRepasDontLaRecetteNExistePas() {
        Menu menu = new Menu(List.of(RECETTE_INEXISTANTE), 2, VALIDE_LE);

        assertThatThrownBy(() -> {
            persistance.enregistrer(UTILISATEUR, menu);
            entites.flush();
        }).isInstanceOf(DataIntegrityViolationException.class).hasMessageContaining("fk_repas_recette");
    }

    @Test
    void laBaseRefuseDeuxMenusPourLeMemeUtilisateur() {
        sql("insert into menu (utilisateur_id, nb_personnes, cree_le) values (" + UTILISATEUR + ", 2, CURRENT_TIMESTAMP)");

        assertThatThrownBy(() -> sql("insert into menu (utilisateur_id, nb_personnes, cree_le) values ("
                + UTILISATEUR + ", 3, CURRENT_TIMESTAMP)"))
                .isInstanceOf(PersistenceException.class);
    }

    @Test
    void laBaseRefuseUnMenuSansPersonne() {
        assertThatThrownBy(() -> sql("insert into menu (utilisateur_id, nb_personnes, cree_le) values ("
                + UTILISATEUR + ", 0, CURRENT_TIMESTAMP)"))
                .isInstanceOf(PersistenceException.class);
    }

    /** Écrit en base puis vide le cache JPA : la lecture suivante vient vraiment de la base. */
    private void relireDepuisLaBase() {
        entites.flush();
        entites.clear();
    }

    private void sql(String instruction) {
        entites.getEntityManager().createNativeQuery(instruction).executeUpdate();
    }

    private long compter(String requete) {
        return ((Number) entites.getEntityManager().createNativeQuery(requete).getSingleResult()).longValue();
    }
}
