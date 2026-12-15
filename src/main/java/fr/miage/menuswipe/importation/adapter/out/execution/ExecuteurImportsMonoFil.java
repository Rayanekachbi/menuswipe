package fr.miage.menuswipe.importation.adapter.out.execution;

import fr.miage.menuswipe.importation.application.port.out.ExecuteurImports;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Un seul fil pour tous les imports : ils s'exécutent l'un après l'autre, comme l'exige
 * {@link ExecuteurImports}. Un import demandé pendant un autre attend son tour, avec le statut EN_COURS.
 */
public final class ExecuteurImportsMonoFil implements ExecuteurImports, AutoCloseable {

    private static final long ATTENTE_ARRET_SECONDES = 10;

    private final ExecutorService fil = Executors.newSingleThreadExecutor(
            Thread.ofPlatform().name("import-recettes").factory());

    @Override
    public void executer(Runnable tache) {
        fil.execute(tache);
    }

    /**
     * Appelée par Spring à l'arrêt de l'application : l'import en cours est interrompu sans avancer
     * son curseur, et il est marqué échoué au démarrage suivant.
     */
    @Override
    public void close() {
        fil.shutdownNow();
        try {
            fil.awaitTermination(ATTENTE_ARRET_SECONDES, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
