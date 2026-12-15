package fr.miage.menuswipe.importation.adapter.out.laya;

import fr.miage.menuswipe.catalogue.domain.Etiquettes;
import fr.miage.menuswipe.importation.application.port.out.EtiqueteurRecette;
import fr.miage.menuswipe.importation.domain.etiquetage.EtiquetageIndisponibleException;
import fr.miage.menuswipe.importation.domain.etiquetage.RecetteAEtiqueter;
import fr.miage.menuswipe.importation.domain.etiquetage.ReglesAbstention;
import fr.miage.menuswipe.importation.domain.etiquetage.ReponseModele;
import fr.miage.menuswipe.importation.domain.etiquetage.ReponsesEtiquetage;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

/**
 * Étiquetage par Laya, servi par {@code laya-serve} : {@code POST /v1/systemone} avec la description
 * de la recette ({@code state}) et deux questions {@code choice} à 3 options, prix et healthy.
 *
 * <p>Avec {@code min_confidence}, Laya marque chaque réponse : {@code abstention} vaut {@code passed},
 * {@code abstained} ou {@code unevaluated}, et {@code low_confidence} signale une confiance sous le seuil.
 * Le canal « vega » (textes longs, médias) répond, lui, par {@code abstain} et {@code prediction_set}.
 * Tous ces signaux sont transmis au domaine, qui décide (voir {@code ReglesAbstention}).
 */
public final class EtiqueteurLaya implements EtiqueteurRecette {

    static final String QUESTION_PRIX = "prix";
    static final String QUESTION_HEALTHY = "healthy";
    private static final Set<String> ABSTENTIONS = Set.of("abstained", "unevaluated");
    private static final String PREFIXE_MODELE = "laya-";

    private final HttpClient client;
    private final URI adresse;
    private final Optional<String> cle;
    private final String modele;
    private final double confianceMin;
    private final Duration delaiReponse;
    private final JsonMapper json = JsonMapper.builder().build();
    private final ObjectNode questions = questions(json);

    /**
     * @param base         adresse du serveur Laya, par exemple http://laya:8000
     * @param cle          clé d'API de laya-serve (en-tête Bearer), absente si le serveur n'en demande pas
     * @param modele       modèle demandé : « multilingual » pour du français
     * @param confianceMin seuil de confiance sous lequel Laya s'abstient
     */
    public EtiqueteurLaya(URI base, Optional<String> cle, String modele, double confianceMin, Duration delaiReponse) {
        this.adresse = Objects.requireNonNull(base).resolve("/v1/systemone");
        this.cle = Objects.requireNonNull(cle).filter(valeur -> !valeur.isBlank());
        this.modele = Objects.requireNonNull(modele);
        if (!(confianceMin >= 0 && confianceMin <= 1)) {
            throw new IllegalArgumentException("La confiance minimale doit être comprise entre 0 et 1.");
        }
        this.confianceMin = confianceMin;
        this.delaiReponse = Objects.requireNonNull(delaiReponse);
        this.client = HttpClient.newBuilder().connectTimeout(delaiReponse).build();
    }

    /** Les réponses de Laya passent par la règle d'abstention : mieux vaut aucune pastille qu'une pastille fausse. */
    @Override
    public Etiquettes etiqueter(RecetteAEtiqueter recette) {
        return ReglesAbstention.etiquettes(interroger(description(recette)));
    }

    /** Texte soumis au modèle : le nom de la recette et ses ingrédients. */
    static String description(RecetteAEtiqueter recette) {
        return "Recette : " + recette.nom() + ". Ingrédients : " + String.join(", ", recette.ingredients()) + ".";
    }

    ReponsesEtiquetage interroger(String descriptionRecette) {
        HttpRequest.Builder requete = HttpRequest.newBuilder(adresse)
                .timeout(delaiReponse)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(corps(descriptionRecette)));
        cle.ifPresent(valeur -> requete.header("Authorization", "Bearer " + valeur));
        try {
            HttpResponse<String> reponse = client.send(requete.build(), HttpResponse.BodyHandlers.ofString());
            if (reponse.statusCode() != 200) {
                throw new EtiquetageIndisponibleException("Laya a répondu HTTP " + reponse.statusCode());
            }
            return lireReponse(json.readTree(reponse.body()));
        } catch (IOException e) {
            throw new EtiquetageIndisponibleException("Laya injoignable : " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new EtiquetageIndisponibleException("appel à Laya interrompu");
        } catch (JacksonException e) {
            throw new EtiquetageIndisponibleException("réponse de Laya illisible");
        }
    }

    private String corps(String descriptionRecette) {
        ObjectNode corps = json.createObjectNode();
        corps.put("state", descriptionRecette);
        corps.set("questions", questions);
        corps.put("model", modele);
        corps.put("min_confidence", confianceMin);
        return json.writeValueAsString(corps);
    }

    /**
     * Les questions de la fiche F4 : des clés neutres, le sens est porté par la description des options.
     * L'ordre des options compte (Laya renvoie la clé de l'option choisie d'après sa position) : on le fixe.
     */
    private static ObjectNode questions(JsonMapper json) {
        ObjectNode questions = json.createObjectNode();
        questions.set(QUESTION_PRIX, question(json, "Quel est le coût indicatif des ingrédients de cette recette ?",
                "abordable : surtout des ingrédients de base peu chers (pâtes, riz, pommes de terre, œufs,"
                        + " légumes courants, légumineuses)",
                "moyen : viande ou poisson courants, fromage, ou quelques produits un peu plus chers",
                "cher : produits coûteux ou de luxe (viande de bœuf noble, fruits de mer, poisson noble,"
                        + " foie gras, truffe, safran)"));
        questions.set(QUESTION_HEALTHY, question(json, "Cette recette est-elle saine sur le plan nutritionnel ?",
                "gourmand : riche en sucre, en matières grasses, en friture, en charcuterie ou en produits"
                        + " transformés",
                "équilibré : apports variés, avec une part modérée d'ingrédients gras ou sucrés",
                "healthy : surtout des légumes, fruits, légumineuses, céréales complètes ou protéines maigres,"
                        + " avec peu de sucre et de matières grasses"));
        return questions;
    }

    /** Question à choix : l'option {@code n} (1, 2, 3) devient le niveau {@code n}. */
    private static ObjectNode question(JsonMapper json, String instructions, String... options) {
        ObjectNode criteres = json.createObjectNode();
        for (int niveau = 1; niveau <= options.length; niveau++) {
            criteres.put(Integer.toString(niveau), options[niveau - 1]);
        }
        ObjectNode question = json.createObjectNode();
        question.put("type", "choice");
        question.put("instructions", instructions);
        question.set("criteria", criteres);
        return question;
    }

    ReponsesEtiquetage lireReponse(JsonNode racine) {
        JsonNode reponses = racine.path("answers");
        if (!reponses.isObject()) {
            throw new EtiquetageIndisponibleException("réponse de Laya sans « answers »");
        }
        return new ReponsesEtiquetage(nomModele(), reponse(reponses.path(QUESTION_PRIX)),
                reponse(reponses.path(QUESTION_HEALTHY)));
    }

    /**
     * Nom enregistré avec les étiquettes, pour savoir plus tard quel modèle les a posées. C'est le modèle
     * demandé : le champ {@code model} de la réponse vaut « laya-rl-agent » quel que soit le modèle.
     */
    private String nomModele() {
        String complet = modele.startsWith(PREFIXE_MODELE) ? modele : PREFIXE_MODELE + modele;
        return complet.length() > Etiquettes.LONGUEUR_MODELE_MAX
                ? complet.substring(0, Etiquettes.LONGUEUR_MODELE_MAX)
                : complet;
    }

    /** Une réponse absente ou sans choix devient une réponse sans choix : le niveau restera inconnu. */
    private static ReponseModele reponse(JsonNode reponse) {
        JsonNode choix = reponse.path("choice");
        boolean abstention = reponse.path("abstain").asBoolean(false)
                || ABSTENTIONS.contains(reponse.path("abstention").asString(""))
                || reponse.path("low_confidence").asBoolean(false);
        return new ReponseModele(
                choix.isString() ? Optional.of(choix.stringValue()) : Optional.empty(),
                ensemblePrediction(reponse.path("prediction_set")),
                abstention);
    }

    private static Optional<Set<String>> ensemblePrediction(JsonNode ensemble) {
        if (!ensemble.isArray()) {
            return Optional.empty();
        }
        Set<String> options = new LinkedHashSet<>();
        for (JsonNode option : ensemble.values()) {
            if (option.isString()) {
                options.add(option.stringValue());
            }
        }
        return Optional.of(options);
    }
}
