package fr.miage.menuswipe.utilisateur.adapter.out.persistence;

import fr.miage.menuswipe.utilisateur.application.port.in.TransactionsUtilisateur;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import java.util.Objects;
import java.util.function.Supplier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
public class TransactionsUtilisateurJpa implements TransactionsUtilisateur {

    @PersistenceContext
    private EntityManager entites;

    @Override
    @Transactional(
            propagation = Propagation.REQUIRES_NEW,
            isolation = Isolation.READ_COMMITTED
    )
    public <T> T executer(long utilisateurId, Supplier<T> action) {
        if (utilisateurId <= 0) {
            throw new IllegalArgumentException("L'identifiant doit être positif.");
        }

        Objects.requireNonNull(action, "L'action est obligatoire.");

        // Cette ligne existe avant le premier apprentissage : elle sert de verrou.
        entites.find(
                UtilisateurJpa.class,
                utilisateurId,
                LockModeType.PESSIMISTIC_WRITE
        );

        return action.get();
    }
}