package fr.miage.menuswipe.flux.adapter.out.persistence;

import fr.miage.menuswipe.flux.domain.model.Proposition;
import fr.miage.menuswipe.flux.domain.model.VecteurCaracteristiques;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Une proposition conserve le vecteur exact utilisé lors de sa création. */
@Entity
@Immutable
@Table(name = "proposition")
class PropositionJpa {

    @Id
    private Long id;

    @Column(name = "utilisateur_id", nullable = false)
    private Long utilisateurId;

    @Column(name = "recette_id", nullable = false)
    private Long recetteId;

    @Column(name = "presentee_le", nullable = false)
    private Instant presenteeLe;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(
            name = "vecteur",
            nullable = false,
            columnDefinition = "double precision array"
    )
    private double[] vecteur;

    @Column(name = "version_caracteristiques", nullable = false)
    private int versionCaracteristiques;

    protected PropositionJpa() {
        // Constructeur requis par JPA.
    }

    PropositionJpa(Proposition proposition, FormatPersistanceFlux format) {
        id = FormatPersistanceFlux.identifiant(
                proposition.propositionId()
        );
        utilisateurId = FormatPersistanceFlux.identifiant(
                proposition.utilisateurId()
        );
        recetteId = FormatPersistanceFlux.identifiant(
                proposition.recetteId()
        );

        presenteeLe = proposition.dateProposition();
        vecteur = proposition.caracteristiques().copieValeurs();

        versionCaracteristiques = format.versVersionStockee(
                proposition.caracteristiques().versionDictionnaire()
        );
    }

    Proposition versDomaine(FormatPersistanceFlux format) {
        return new Proposition(
                id.toString(),
                utilisateurId.toString(),
                recetteId.toString(),
                presenteeLe,
                new VecteurCaracteristiques(
                        format.versVersionDictionnaire(versionCaracteristiques),
                        vecteur
                )
        );
    }
}