package fr.miage.menuswipe.flux.adapter.out.persistence;

import fr.miage.menuswipe.flux.domain.model.Reaction;
import fr.miage.menuswipe.flux.domain.model.TypeReaction;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "reaction")
class ReactionJpa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "proposition_id", nullable = false, unique = true)
    private Long propositionId;

    @Column(nullable = false, length = 10)
    private String type;

    @Column(name = "enregistree_le", nullable = false)
    private Instant enregistreeLe;

    protected ReactionJpa() {
        // Requis par JPA.
    }

    ReactionJpa(Reaction reaction) {
        propositionId = FormatPersistanceFlux.identifiant(
                reaction.propositionId()
        );
        type = reaction.type().name();
        enregistreeLe = reaction.dateReaction();
    }

    Reaction versDomaine(long utilisateurId) {
        return new Reaction(
                Long.toString(utilisateurId),
                propositionId.toString(),
                TypeReaction.valueOf(type),
                enregistreeLe
        );
    }
}