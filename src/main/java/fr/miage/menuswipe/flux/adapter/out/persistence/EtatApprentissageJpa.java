package fr.miage.menuswipe.flux.adapter.out.persistence;

import fr.miage.menuswipe.flux.domain.model.EtatLinUcb;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.dao.DataIntegrityViolationException;

@Entity
@Table(name = "etat_apprentissage")
class EtatApprentissageJpa {

    @Id
    @Column(name = "utilisateur_id")
    private Long utilisateurId;

    @Column(nullable = false)
    private int dimension;

    @Column(name = "version_caracteristiques", nullable = false)
    private int versionCaracteristiques;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(
            name = "matrice_a",
            nullable = false,
            columnDefinition = "double precision array"
    )
    private double[] matriceA;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(
            name = "vecteur_b",
            nullable = false,
            columnDefinition = "double precision array"
    )
    private double[] vecteurB;

    @Version
    @Column(nullable = false)
    private Long revision;

    @Column(name = "modifie_le", nullable = false)
    private Instant modifieLe;

    protected EtatApprentissageJpa() {
        // Requis par JPA.
    }

    EtatApprentissageJpa(
            long utilisateurId,
            EtatLinUcb etat,
            FormatPersistanceFlux format
    ) {
        this.utilisateurId = utilisateurId;
        remplacer(etat, format);
    }

    void remplacer(EtatLinUcb etat, FormatPersistanceFlux format) {
        int nouvelleVersion = format.versVersionStockee(
                etat.versionDictionnaire()
        );

        if (dimension != 0 && versionCaracteristiques != nouvelleVersion) {
            throw new DataIntegrityViolationException(
                    "Un changement de version "
                            + "nécessite une migration du modèle."
            );
        }

        // F4 : l'état grandit avec le catalogue, mais ne rétrécit jamais.
        if (etat.dimension() < dimension) {
            throw new DataIntegrityViolationException(
                    "L'état d'apprentissage ne peut pas rétrécir : "
                            + "un ingrédient n'est jamais supprimé du catalogue."
            );
        }

        dimension = etat.dimension();
        versionCaracteristiques = nouvelleVersion;

        matriceA = new double[Math.multiplyExact(dimension, dimension)];
        vecteurB = new double[dimension];

        for (int i = 0; i < dimension; i++) {
            vecteurB[i] = etat.coefficientB(i);

            for (int j = 0; j < dimension; j++) {
                matriceA[i * dimension + j] = etat.coefficientA(i, j);
            }
        }

        modifieLe = Instant.now();
    }

    EtatLinUcb versDomaine(FormatPersistanceFlux format) {
        double[][] a = new double[dimension][dimension];

        for (int i = 0; i < dimension; i++) {
            System.arraycopy(
                    matriceA,
                    i * dimension,
                    a[i],
                    0,
                    dimension
            );
        }

        return EtatLinUcb.restaurer(
                format.versVersionDictionnaire(versionCaracteristiques),
                a,
                vecteurB
        );
    }
}