package fr.miage.menuswipe.flux.adapter.out.utilisateur;

import fr.miage.menuswipe.utilisateur.domain.Utilisateur;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LecteurUtilisateursCommunTest {

    @Test
    void reconnaitUnUtilisateurExistant() {
        var lecteur = new LecteurUtilisateursCommun(id ->
                Optional.of(new Utilisateur(id, "Utilisateur de test", 2)));

        assertTrue(lecteur.existe("1"));
    }

    @Test
    void renvoieFauxPourUnUtilisateurAbsent() {
        var lecteur = new LecteurUtilisateursCommun(id -> Optional.empty());

        assertFalse(lecteur.existe("99"));
    }

    @Test
    void transmetLeBonIdentifiantAuModuleCommun() {
        var lecteur = new LecteurUtilisateursCommun(id -> {
            assertEquals(42L, id);
            return Optional.of(new Utilisateur(id, "Utilisateur de test", 3));
        });

        assertTrue(lecteur.existe("42"));
    }

    @Test
    void neConsultePasLeModulePourUnIdentifiantInvalide() {
        var lecteur = new LecteurUtilisateursCommun(id -> {
            throw new AssertionError("Le module ne doit pas etre appele.");
        });

        assertFalse(lecteur.existe(null));
        for (String id : List.of("", " ", "abc", "1.5", "0", "-1",
                "9223372036854775808")) {
            assertFalse(lecteur.existe(id), "Identifiant : " + id);
        }
    }

    @Test
    void refuseUneDependanceAbsente() {
        assertThrows(NullPointerException.class,
                () -> new LecteurUtilisateursCommun(null));
    }
}