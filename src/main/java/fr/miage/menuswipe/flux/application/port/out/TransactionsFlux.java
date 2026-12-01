package fr.miage.menuswipe.flux.application.port.out;

import java.util.function.Supplier;

public interface TransactionsFlux {

    /**
     * Exécute toute l'action dans une transaction :
     * toutes les écritures réussissent ensemble,
     * ou aucune n'est conservée.
     *
     * Les actions concernant un même utilisateur doivent
     * être sérialisées, même si son modèle n'existe pas encore.
     *
     * La méthode ne retourne qu'après validation de la transaction.
     */
    <T> T executerPourUtilisateur(
            String utilisateurId,
            Supplier<T> action
    );
}