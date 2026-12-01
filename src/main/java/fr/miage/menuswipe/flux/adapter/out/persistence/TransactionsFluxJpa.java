package fr.miage.menuswipe.flux.adapter.out.persistence;

import fr.miage.menuswipe.flux.application.port.out.TransactionsFlux;
import fr.miage.menuswipe.utilisateur.application.port.in.TransactionsUtilisateur;
import java.util.Objects;
import java.util.function.Supplier;
import org.springframework.stereotype.Component;

@Component
public class TransactionsFluxJpa implements TransactionsFlux {

    private final TransactionsUtilisateur transactions;

    public TransactionsFluxJpa(TransactionsUtilisateur transactions) {
        this.transactions = Objects.requireNonNull(transactions);
    }

    @Override
    public <T> T executerPourUtilisateur(
            String utilisateurId,
            Supplier<T> action
    ) {
        return transactions.executer(
                FormatPersistanceFlux.identifiant(utilisateurId),
                action
        );
    }
}