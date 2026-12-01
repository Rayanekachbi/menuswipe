package fr.miage.menuswipe.flux.adapter.out.persistence;

import fr.miage.menuswipe.flux.domain.model.Proposition;
import fr.miage.menuswipe.flux.domain.model.Reaction;
import fr.miage.menuswipe.flux.domain.model.TypeReaction;
import fr.miage.menuswipe.flux.domain.model.VecteurCaracteristiques;
import jakarta.persistence.PersistenceException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({
        DepotReactionsJpa.class,
        DepotPropositionsJpa.class,
        FormatPersistanceFlux.class
})
class DepotReactionsJpaIT {

    private static final Instant DATE =
            Instant.parse("2026-12-01T08:00:00Z");

    @Autowired
    private DepotReactionsJpa reactions;

    @Autowired
    private DepotPropositionsJpa propositions;

    @Autowired
    private TestEntityManager entites;

    @BeforeEach
    void preparer() {
        sql("insert into utilisateur (id, nom, nb_personnes) "
                + "values (101, 'Test A', 2)");

        sql("insert into utilisateur (id, nom, nb_personnes) "
                + "values (102, 'Test B', 1)");

        for (int id = 201; id <= 203; id++) {
            sql("insert into recette (id, nom, portions, source) "
                    + "values (" + id + ", 'Recette " + id + "', 2, 'TEST')");
        }

        proposition("1001", "101", "201");
        proposition("1002", "101", "201");
        proposition("1003", "101", "202");
        proposition("1004", "102", "201");
        proposition("1005", "101", "201");
        proposition("1006", "101", "203");
    }

    @Test
    void enregistreEtRelitUneReaction() {
        Reaction reaction = new Reaction(
                "101", "1001", TypeReaction.AIME, DATE
        );

        reactions.enregistrer(reaction);
        entites.clear();

        assertEquals(
                reaction,
                reactions.trouverParPropositionId("1001").orElseThrow()
        );
        assertTrue(reactions.trouverParPropositionId("1002").isEmpty());
    }

    @Test
    void laBaseRefuseDeuxReactionsPourUneProposition() {
        enregistrer("1001", TypeReaction.AIME, DATE);
        entites.clear();

        var erreur = assertThrows(
                PersistenceException.class,
                () -> enregistrer(
                        "1001", TypeReaction.PASSE, DATE.plusSeconds(1)
                )
        );

        assertTrue(
                erreur.getMessage().contains("uk_reaction_proposition")
        );
    }

    @Test
    void refuseUneReactionPourLaPropositionDUnAutreUtilisateur() {
        assertThrows(
                DataIntegrityViolationException.class,
                () -> reactions.enregistrer(
                        new Reaction("102", "1001", TypeReaction.AIME, DATE)
                )
        );
    }

    @Test
    void seulesLesDernieresReactionsAimeComptentPourChaqueUtilisateur() {
        enregistrer(
                "1001", TypeReaction.AIME, DATE.minus(3, ChronoUnit.DAYS)
        );
        enregistrer(
                "1002", TypeReaction.PASSE, DATE.minus(1, ChronoUnit.DAYS)
        );
        enregistrer(
                "1003", TypeReaction.AIME, DATE.minus(5, ChronoUnit.DAYS)
        );

        reactions.enregistrer(
                new Reaction("102", "1004", TypeReaction.AIME, DATE)
        );

        entites.clear();

        assertEquals(
                Set.of("202"),
                reactions.trouverRecetteIdsAimees("101")
        );
        assertEquals(
                Set.of("201"),
                reactions.trouverRecetteIdsAimees("102")
        );

        assertEquals(
                Map.of(
                        "201", DATE.minus(1, ChronoUnit.DAYS),
                        "202", DATE.minus(5, ChronoUnit.DAYS)
                ),
                reactions.trouverDernieresDatesParRecette("101")
        );
    }

    @Test
    void departageLesDatesEgalesParLIdentifiantDeReaction() {
        enregistrer("1001", TypeReaction.AIME, DATE);
        enregistrer("1002", TypeReaction.PASSE, DATE);

        assertTrue(reactions.trouverRecetteIdsAimees("101").isEmpty());

        enregistrer("1005", TypeReaction.AIME, DATE);

        assertEquals(
                Set.of("201"),
                reactions.trouverRecetteIdsAimees("101")
        );
    }

    @Test
    void laPeriodeInclutSesBornesEtConserveLesAimeMemeSuivisDUnPasse() {
        Instant debut = DATE.minus(7, ChronoUnit.DAYS);

        enregistrer("1001", TypeReaction.AIME, debut);
        enregistrer("1002", TypeReaction.PASSE, DATE);
        enregistrer("1003", TypeReaction.AIME, DATE);
        enregistrer("1006", TypeReaction.AIME, debut.minusSeconds(1));

        reactions.enregistrer(
                new Reaction("102", "1004", TypeReaction.AIME, DATE)
        );

        assertEquals(
                Set.of("201", "202"),
                reactions.trouverRecetteIdsAimeesEntre("101", debut, DATE)
        );

        assertTrue(
                reactions.trouverRecetteIdsAimeesEntre(
                        "101",
                        DATE.plusSeconds(1),
                        DATE.plusSeconds(2)
                ).isEmpty()
        );
    }

    @Test
    void unHistoriqueVideDonneDesResultatsVides() {
        assertTrue(reactions.trouverRecetteIdsAimees("101").isEmpty());
        assertTrue(reactions.trouverDernieresDatesParRecette("101").isEmpty());

        assertTrue(
                reactions.trouverRecetteIdsAimeesEntre(
                        "101", DATE, DATE
                ).isEmpty()
        );
    }

    private void enregistrer(
            String propositionId,
            TypeReaction type,
            Instant date
    ) {
        reactions.enregistrer(
                new Reaction("101", propositionId, type, date)
        );
    }

    private void proposition(
            String id,
            String utilisateurId,
            String recetteId
    ) {
        propositions.enregistrer(
                new Proposition(
                        id,
                        utilisateurId,
                        recetteId,
                        DATE.minus(10, ChronoUnit.DAYS),
                        new VecteurCaracteristiques(
                                "ingredients-v1",
                                new double[]{1, 1, 0.5}
                        )
                )
        );
    }

    private void sql(String instruction) {
        entites.getEntityManager()
                .createNativeQuery(instruction)
                .executeUpdate();
    }
}