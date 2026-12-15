package fr.miage.menuswipe.catalogue.adapter.out.persistence;

import static fr.miage.menuswipe.catalogue.adapter.out.persistence.ColonnesSql.entierFacultatif;
import static fr.miage.menuswipe.catalogue.adapter.out.persistence.ColonnesSql.valeurOuNull;

import fr.miage.menuswipe.catalogue.application.port.out.CatalogueEcriture;
import fr.miage.menuswipe.catalogue.domain.CompositionRecette;
import fr.miage.menuswipe.catalogue.domain.Etiquettes;
import fr.miage.menuswipe.catalogue.domain.Ingredient;
import fr.miage.menuswipe.catalogue.domain.IngredientDemande;
import fr.miage.menuswipe.catalogue.domain.NouvelleRecette;
import fr.miage.menuswipe.catalogue.domain.RecetteAjoutee;
import fr.miage.menuswipe.catalogue.domain.Unite;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.Set;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Écriture du catalogue en SQL : les entités JPA du catalogue sont en lecture seule ({@code @Immutable}),
 * et une recette s'écrit en trois insertions simples.
 */
@Repository
class CatalogueEcritureJdbc implements CatalogueEcriture {

    private static final String COLONNE_ID = "id";

    private final JdbcClient jdbc;

    CatalogueEcritureJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Ingredient> ingredients() {
        return jdbc.sql("select id, nom, unite, taille_paquet from ingredient order by id")
                .query((ligne, rang) -> new Ingredient(
                        ligne.getLong("id"),
                        ligne.getString("nom"),
                        Unite.valueOf(ligne.getString("unite")),
                        entierFacultatif(ligne, "taille_paquet")))
                .list();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompositionRecette> compositionsRecettesActives() {
        Map<Long, Set<Long>> ingredientsParRecette = new HashMap<>();
        jdbc.sql("select ri.recette_id, ri.ingredient_id from recette_ingredient ri "
                        + "join recette r on r.id = ri.recette_id where r.active = true")
                .query(ligne -> {
                    ingredientsParRecette.computeIfAbsent(ligne.getLong("recette_id"), id -> new HashSet<>())
                            .add(ligne.getLong("ingredient_id"));
                });
        return jdbc.sql("select id, nom from recette where active = true order by id")
                .query((ligne, rang) -> new CompositionRecette(
                        ligne.getLong("id"),
                        ligne.getString("nom"),
                        ingredientsParRecette.getOrDefault(ligne.getLong("id"), Set.of())))
                .list();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existeUrl(String url) {
        return jdbc.sql("select count(*) from recette where url = :url")
                .param("url", url)
                .query(Long.class)
                .single() > 0;
    }

    @Override
    @Transactional
    public RecetteAjoutee enregistrer(NouvelleRecette recette) {
        long recetteId = insererRecette(recette);
        List<Ingredient> crees = new ArrayList<>();
        for (NouvelleRecette.Ligne ligne : recette.lignes()) {
            long ingredientId = switch (ligne.ingredient()) {
                case IngredientDemande.Existant existant -> existant.id();
                case IngredientDemande.Nouveau nouveau -> {
                    Ingredient cree = creerIngredient(nouveau);
                    crees.add(cree);
                    yield cree.id();
                }
            };
            insererLigne(recetteId, ingredientId, ligne.quantite());
        }
        return new RecetteAjoutee(recetteId, crees);
    }

    /** Seules les recettes importées ont un lien ; leurs lignes partent avec elles (ON DELETE CASCADE). */
    @Override
    @Transactional
    public void supprimerRecettesImportees() {
        jdbc.sql("delete from recette where url is not null").update();
    }

    private void insererLigne(long recetteId, long ingredientId, int quantite) {
        jdbc.sql("insert into recette_ingredient (recette_id, ingredient_id, quantite) "
                        + "values (:recette, :ingredient, :quantite)")
                .param("recette", recetteId)
                .param("ingredient", ingredientId)
                .param("quantite", quantite)
                .update();
    }

    private Ingredient creerIngredient(IngredientDemande.Nouveau nouveau) {
        KeyHolder cle = new GeneratedKeyHolder();
        jdbc.sql("insert into ingredient (nom, unite) values (:nom, :unite)")
                .param("nom", nouveau.nom())
                .param("unite", nouveau.unite().name())
                .update(cle, COLONNE_ID);
        return new Ingredient(identifiantGenere(cle), nouveau.nom(), nouveau.unite(), OptionalInt.empty());
    }

    private long insererRecette(NouvelleRecette recette) {
        Etiquettes etiquettes = recette.etiquettes();
        KeyHolder cle = new GeneratedKeyHolder();
        jdbc.sql("insert into recette (nom, portions, source, url, active, niveau_prix, niveau_healthy, "
                        + "modele_etiquetage, duree_preparation_minutes, photo_url) "
                        + "values (:nom, :portions, :source, :url, true, :prix, :healthy, :modele, :duree, :photo)")
                .param("nom", recette.nom())
                .param("portions", recette.portions())
                .param("source", recette.source())
                .param("url", recette.url())
                .param("prix", valeurOuNull(etiquettes.niveauPrix()), Types.SMALLINT)
                .param("healthy", valeurOuNull(etiquettes.niveauHealthy()), Types.SMALLINT)
                .param("modele", etiquettes.modele().orElse(null), Types.VARCHAR)
                .param("duree", valeurOuNull(recette.dureePreparationMinutes()), Types.INTEGER)
                .param("photo", recette.photo().orElse(null), Types.VARCHAR)
                .update(cle, COLONNE_ID);
        return identifiantGenere(cle);
    }

    private static long identifiantGenere(KeyHolder cle) {
        return Objects.requireNonNull(cle.getKey(), "La base n'a pas renvoyé d'identifiant.").longValue();
    }
}
