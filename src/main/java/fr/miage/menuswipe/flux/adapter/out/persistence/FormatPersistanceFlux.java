package fr.miage.menuswipe.flux.adapter.out.persistence;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.stereotype.Component;

/** Correspondance entre la version Java et la version numérique en base. */
@Component
public final class FormatPersistanceFlux {

    private final String versionDictionnaire;
    private final int versionStockage;

    public FormatPersistanceFlux(
            @Value("${flux.version-dictionnaire:ingredients-v1}")
            String versionDictionnaire,
            @Value("${flux.version-stockage:1}")
            int versionStockage
    ) {
        if (versionDictionnaire == null
                || versionDictionnaire.isBlank()
                || versionStockage < 1) {
            throw new IllegalArgumentException(
                    "La version des caractéristiques est invalide."
            );
        }

        this.versionDictionnaire = versionDictionnaire;
        this.versionStockage = versionStockage;
    }

    public String versionDictionnaire() {
        return versionDictionnaire;
    }

    public int versVersionStockee(String version) {
        if (!versionDictionnaire.equals(version)) {
            throw new IllegalArgumentException(
                    "La version du vecteur ne correspond pas à la configuration."
            );
        }

        return versionStockage;
    }

    public String versVersionDictionnaire(int version) {
        if (version != versionStockage) {
            throw new DataRetrievalFailureException(
                    "La version enregistrée en base n'est pas prise en charge."
            );
        }

        return versionDictionnaire;
    }

    public static long identifiant(String valeur) {
        final long id;

        try {
            id = Long.parseLong(valeur);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "L'identifiant doit être un entier positif.",
                    exception
            );
        }

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "L'identifiant doit être un entier positif."
            );
        }

        return id;
    }
}