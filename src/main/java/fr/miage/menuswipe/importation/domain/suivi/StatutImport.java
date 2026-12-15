package fr.miage.menuswipe.importation.domain.suivi;

public enum StatutImport {
    EN_COURS,
    TERMINE,
    /** Le listing du site a échoué, ou l'application s'est arrêtée pendant l'import. */
    ECHOUE
}
