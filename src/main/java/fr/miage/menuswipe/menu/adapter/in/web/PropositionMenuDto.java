package fr.miage.menuswipe.menu.adapter.in.web;

import fr.miage.menuswipe.menu.domain.PropositionMenu;
import fr.miage.menuswipe.menu.domain.RepasPropose;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/** Réponse de POST …/menu/apercus : une proposition calculée, non enregistrée. */
record PropositionMenuDto(
        int nombrePersonnes,
        @Schema(description = "Somme des utilités estimées par F1") double utiliteTotale,
        @Schema(description = "Somme des fractions de paquet non utilisées") double restes,
        @Schema(description = "utiliteTotale − μ × restes") double score,
        List<RepasProposeDto> repas) {

    record RepasProposeDto(long recetteId, String nom, double utilite,
                           @Schema(description = "Recette jamais swipée imposée au menu") boolean aventure) {

        static RepasProposeDto depuis(RepasPropose repas) {
            return new RepasProposeDto(repas.candidate().id(), repas.candidate().recette().nom(),
                    repas.candidate().utilite(), repas.aventure());
        }
    }

    static PropositionMenuDto depuis(PropositionMenu proposition) {
        return new PropositionMenuDto(proposition.nombrePersonnes(), proposition.utiliteTotale(),
                proposition.restes(), proposition.score(),
                proposition.repas().stream().map(RepasProposeDto::depuis).toList());
    }
}
