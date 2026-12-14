package fr.miage.menuswipe.catalogue.adapter.out.persistence;

import static fr.miage.menuswipe.catalogue.adapter.out.persistence.ColonnesSql.entierFacultatif;

import fr.miage.menuswipe.catalogue.application.port.in.ConsulterEtiquettes;
import fr.miage.menuswipe.catalogue.domain.Etiquettes;
import fr.miage.menuswipe.catalogue.domain.InformationsRecette;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** Projection de lecture, comme {@link ConsultationCatalogueFluxJpa} : aucune règle à appliquer entre la base et l'API. */
@Repository
@Transactional(readOnly = true)
class ConsultationEtiquettesJdbc implements ConsulterEtiquettes {

    private final JdbcClient jdbc;

    ConsultationEtiquettesJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<InformationsRecette> informations(long recetteId) {
        return jdbc.sql("select niveau_prix, niveau_healthy, modele_etiquetage, duree_preparation_minutes, "
                        + "photo_url from recette where id = :id")
                .param("id", recetteId)
                .query((ligne, rang) -> new InformationsRecette(
                        recetteId,
                        new Etiquettes(
                                entierFacultatif(ligne, "niveau_prix"),
                                entierFacultatif(ligne, "niveau_healthy"),
                                Optional.ofNullable(ligne.getString("modele_etiquetage"))),
                        entierFacultatif(ligne, "duree_preparation_minutes"),
                        Optional.ofNullable(ligne.getString("photo_url"))))
                .optional();
    }
}
