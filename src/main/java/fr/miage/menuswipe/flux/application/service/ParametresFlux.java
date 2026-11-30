package fr.miage.menuswipe.flux.application.service;

import java.time.Duration;

public record ParametresFlux(
        String versionCaracteristiques,
        double lambda,
        double alpha,
        Duration delaiExclusion
) {
    public ParametresFlux {
        if (versionCaracteristiques == null
                || versionCaracteristiques.isBlank()) {
            throw new IllegalArgumentException(
                    "La version des caractéristiques est obligatoire."
            );
        }

        if (!Double.isFinite(lambda) || lambda <= 0) {
            throw new IllegalArgumentException(
                    "Lambda doit être fini et strictement positif."
            );
        }

        if (!Double.isFinite(alpha) || alpha < 0) {
            throw new IllegalArgumentException(
                    "Alpha doit être fini et positif ou nul."
            );
        }

        if (delaiExclusion == null || delaiExclusion.isNegative()) {
            throw new IllegalArgumentException(
                    "Le délai d'exclusion doit être positif ou nul."
            );
        }
    }
}