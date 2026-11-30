package fr.miage.menuswipe.utilisateur.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import fr.miage.menuswipe.utilisateur.domain.Utilisateur;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(UtilisateurPersistance.class)
class UtilisateurPersistanceIT {

    @Autowired
    private UtilisateurPersistance persistance;

    @Autowired
    private TestEntityManager entites;

    @Test
    void utilisateurLuAvecSonNombreDePersonnes() {
        entites.getEntityManager()
                .createNativeQuery("insert into utilisateur (id, nom, nb_personnes) values (1001, 'Test', 3)")
                .executeUpdate();

        assertThat(persistance.trouver(1001)).contains(new Utilisateur(1001, "Test", 3));
    }

    @Test
    void utilisateurInconnuAbsent() {
        assertThat(persistance.trouver(1001)).isEmpty();
    }
}
