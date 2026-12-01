package fr.miage.menuswipe.flux.application.port.in;

import fr.miage.menuswipe.flux.domain.model.Reaction;
import fr.miage.menuswipe.flux.domain.model.TypeReaction;

public interface EnregistrerReaction {

    Reaction enregistrer(
            String utilisateurId,
            String propositionId,
            TypeReaction type
    );
}