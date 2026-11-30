package fr.miage.menuswipe.menu.application.port.in;

import java.util.List;

/** Enregistre le menu validé par l'utilisateur, en remplaçant l'éventuel menu existant. */
public interface EnregistrerMenu {

    ResultatEnregistrement enregistrer(long utilisateurId, List<Long> recettes, int nombrePersonnes);
}
