package fr.miage.menuswipe.flux.adapter.out.persistence;

import fr.miage.menuswipe.flux.application.port.out.EffaceurPreferences;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** Suppressions dans l'ordre des clés étrangères : une réaction désigne une proposition. */
@Repository
class EffaceurPreferencesJdbc implements EffaceurPreferences {

    private final JdbcClient jdbc;

    EffaceurPreferencesJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    @Transactional
    public void effacer(String utilisateurId) {
        long id = FormatPersistanceFlux.identifiant(utilisateurId);
        jdbc.sql("delete from reaction where proposition_id in "
                        + "(select id from proposition where utilisateur_id = :utilisateur)")
                .param("utilisateur", id)
                .update();
        jdbc.sql("delete from proposition where utilisateur_id = :utilisateur")
                .param("utilisateur", id)
                .update();
        jdbc.sql("delete from etat_apprentissage where utilisateur_id = :utilisateur")
                .param("utilisateur", id)
                .update();
    }

    @Override
    @Transactional
    public void effacerTout() {
        jdbc.sql("delete from reaction").update();
        jdbc.sql("delete from proposition").update();
        jdbc.sql("delete from etat_apprentissage").update();
    }
}
