package fr.miage.menuswipe.importation.domain.suivi;

import fr.miage.menuswipe.importation.domain.SiteSource;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Un import de recettes, lancé par un clic. Il est asynchrone : le front suit son statut et ses compteurs.
 * Invariants : un import en cours n'a pas de fin ; un import fini a une fin, postérieure à son début.
 */
public record Import(long id, SiteSource site, StatutImport statut, Instant debut, Optional<Instant> fin,
                     RapportImport rapport) {

    public Import {
        if (id <= 0) {
            throw new IllegalArgumentException("L'identifiant d'un import est strictement positif.");
        }
        Objects.requireNonNull(site);
        Objects.requireNonNull(statut);
        Objects.requireNonNull(debut);
        Objects.requireNonNull(fin);
        Objects.requireNonNull(rapport);
        if ((statut == StatutImport.EN_COURS) == fin.isPresent()) {
            throw new IllegalArgumentException("Seul un import fini a une date de fin.");
        }
        if (fin.isPresent() && fin.get().isBefore(debut)) {
            throw new IllegalArgumentException("La fin d'un import ne peut pas précéder son début.");
        }
    }

    public static Import demarre(long id, SiteSource site, Instant debut) {
        return new Import(id, site, StatutImport.EN_COURS, debut, Optional.empty(), RapportImport.vide());
    }

    public Import avecRapport(RapportImport nouveauRapport) {
        exigerEnCours();
        return new Import(id, site, statut, debut, fin, nouveauRapport);
    }

    public Import termine(Instant date) {
        exigerEnCours();
        return new Import(id, site, StatutImport.TERMINE, debut, Optional.of(date), rapport);
    }

    public Import echoue(Instant date) {
        exigerEnCours();
        return new Import(id, site, StatutImport.ECHOUE, debut, Optional.of(date), rapport);
    }

    private void exigerEnCours() {
        if (statut != StatutImport.EN_COURS) {
            throw new IllegalStateException("L'import " + id + " est déjà fini.");
        }
    }
}
