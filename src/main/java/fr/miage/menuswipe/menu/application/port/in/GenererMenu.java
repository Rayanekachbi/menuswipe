package fr.miage.menuswipe.menu.application.port.in;

import fr.miage.menuswipe.menu.domain.ParametresGeneration;
import fr.miage.menuswipe.menu.domain.PropositionMenu;

/** Calcule une proposition de menu, sans rien enregistrer. */
public interface GenererMenu {

    PropositionMenu generer(long utilisateurId, ParametresGeneration parametres);
}
