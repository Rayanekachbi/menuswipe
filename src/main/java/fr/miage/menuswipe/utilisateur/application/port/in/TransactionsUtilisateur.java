package fr.miage.menuswipe.utilisateur.application.port.in;

import java.util.function.Supplier;

public interface TransactionsUtilisateur {

    /**
     * Exécute une action dans une transaction indépendante.
     * Verrouille l'utilisateur s'il existe ; l'action vérifie son existence.
     * Retourne seulement après validation de la transaction.
     */
    <T> T executer(long utilisateurId, Supplier<T> action);
}