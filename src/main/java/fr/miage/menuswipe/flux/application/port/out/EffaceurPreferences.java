package fr.miage.menuswipe.flux.application.port.out;

/** Effacement des données du flux : réactions, propositions et état d'apprentissage. */
public interface EffaceurPreferences {

    void effacer(String utilisateurId);

    void effacerTout();
}
