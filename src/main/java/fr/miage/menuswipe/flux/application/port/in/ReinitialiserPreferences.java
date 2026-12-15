package fr.miage.menuswipe.flux.application.port.in;

/** Oublier ce que le flux a appris : propositions, réactions et apprentissage LinUCB (remise à zéro, F4). */
public interface ReinitialiserPreferences {

    /**
     * Le flux de l'utilisateur repart de zéro.
     *
     * @throws fr.miage.menuswipe.flux.domain.exception.RessourceIntrouvableException si l'utilisateur n'existe pas
     */
    void reinitialiser(String utilisateurId);

    /** Pour tous les utilisateurs : avant de retirer les recettes que leurs propositions désignent. */
    void reinitialiserTous();
}
