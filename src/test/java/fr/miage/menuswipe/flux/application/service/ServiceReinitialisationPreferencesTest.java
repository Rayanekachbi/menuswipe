package fr.miage.menuswipe.flux.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.miage.menuswipe.flux.application.port.out.EffaceurPreferences;
import fr.miage.menuswipe.flux.application.port.out.TransactionsFlux;
import fr.miage.menuswipe.flux.domain.exception.RessourceIntrouvableException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

class ServiceReinitialisationPreferencesTest {

    private final FauxEffaceur effaceur = new FauxEffaceur();
    private final FausseTransaction transactions = new FausseTransaction();
    private final ServiceReinitialisationPreferences service = new ServiceReinitialisationPreferences(
            Set.of("1", "2")::contains, effaceur, transactions);

    @Test
    void effaceLeProfilDeLUtilisateurDansSaTransaction() {
        service.reinitialiser("1");

        assertThat(effaceur.operations).containsExactly("effacer 1 dans la transaction de 1");
    }

    @Test
    void unUtilisateurInconnuNEffaceRien() {
        assertThatThrownBy(() -> service.reinitialiser("9"))
                .isInstanceOf(RessourceIntrouvableException.class)
                .hasMessageContaining("9");
        assertThat(effaceur.operations).isEmpty();
    }

    @Test
    void reinitialiserTousEffaceToutesLesDonneesDuFlux() {
        service.reinitialiserTous();

        assertThat(effaceur.operations).containsExactly("effacer tout");
    }

    private final class FauxEffaceur implements EffaceurPreferences {

        final List<String> operations = new ArrayList<>();

        @Override
        public void effacer(String utilisateurId) {
            operations.add("effacer " + utilisateurId + transactions.contexte());
        }

        @Override
        public void effacerTout() {
            operations.add("effacer tout" + transactions.contexte());
        }
    }

    private static final class FausseTransaction implements TransactionsFlux {

        private String utilisateurEnCours;

        @Override
        public <T> T executerPourUtilisateur(String utilisateurId, Supplier<T> action) {
            utilisateurEnCours = utilisateurId;
            try {
                return action.get();
            } finally {
                utilisateurEnCours = null;
            }
        }

        String contexte() {
            return utilisateurEnCours == null ? "" : " dans la transaction de " + utilisateurEnCours;
        }
    }
}
