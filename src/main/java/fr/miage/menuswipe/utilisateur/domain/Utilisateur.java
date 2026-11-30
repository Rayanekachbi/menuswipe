package fr.miage.menuswipe.utilisateur.domain;

/** Utilisateur de l'application ; {@code nombrePersonnes} sert de valeur par défaut aux menus. */
public record Utilisateur(long id, String nom, int nombrePersonnes) {

    public Utilisateur {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'utilisateur est obligatoire.");
        }
        if (nombrePersonnes < 1) {
            throw new IllegalArgumentException("Le nombre de personnes doit être au moins 1.");
        }
    }
}
