package fr.miage.menuswipe.importation.application.port.out;

/**
 * Exécution des imports en arrière-plan, un seul à la fois : les ingrédients sont créés dans l'ordre,
 * et les nouveaux prennent toujours les derniers identifiants (hypothèse de l'agrandissement de F1).
 */
public interface ExecuteurImports {

    void executer(Runnable tache);
}
