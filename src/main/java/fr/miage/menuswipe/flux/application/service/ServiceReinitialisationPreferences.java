package fr.miage.menuswipe.flux.application.service;

import fr.miage.menuswipe.flux.application.port.in.ReinitialiserPreferences;
import fr.miage.menuswipe.flux.application.port.out.EffaceurPreferences;
import fr.miage.menuswipe.flux.application.port.out.LecteurUtilisateurs;
import fr.miage.menuswipe.flux.application.port.out.TransactionsFlux;
import fr.miage.menuswipe.flux.domain.exception.RessourceIntrouvableException;
import java.util.Objects;

/**
 * Remise à zéro du profil appris par le flux.
 *
 * <p>L'effacement d'un utilisateur passe par sa transaction, comme l'enregistrement d'une réaction : une réaction
 * en cours d'enregistrement est soit effacée avec le reste, soit enregistrée après l'effacement, jamais à moitié.
 */
public final class ServiceReinitialisationPreferences implements ReinitialiserPreferences {

    private final LecteurUtilisateurs utilisateurs;
    private final EffaceurPreferences effaceur;
    private final TransactionsFlux transactions;

    public ServiceReinitialisationPreferences(LecteurUtilisateurs utilisateurs, EffaceurPreferences effaceur,
                                              TransactionsFlux transactions) {
        this.utilisateurs = Objects.requireNonNull(utilisateurs);
        this.effaceur = Objects.requireNonNull(effaceur);
        this.transactions = Objects.requireNonNull(transactions);
    }

    @Override
    public void reinitialiser(String utilisateurId) {
        if (!utilisateurs.existe(utilisateurId)) {
            throw new RessourceIntrouvableException("Utilisateur", utilisateurId);
        }
        transactions.executerPourUtilisateur(utilisateurId, () -> {
            effaceur.effacer(utilisateurId);
            return null;
        });
    }

    @Override
    public void reinitialiserTous() {
        effaceur.effacerTout();
    }
}
