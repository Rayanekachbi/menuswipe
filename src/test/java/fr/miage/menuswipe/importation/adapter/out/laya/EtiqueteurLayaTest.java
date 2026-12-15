package fr.miage.menuswipe.importation.adapter.out.laya;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sun.net.httpserver.HttpServer;
import fr.miage.menuswipe.catalogue.domain.Etiquettes;
import fr.miage.menuswipe.importation.domain.etiquetage.EtiquetageIndisponibleException;
import fr.miage.menuswipe.importation.domain.etiquetage.RecetteAEtiqueter;
import fr.miage.menuswipe.importation.domain.etiquetage.ReponseModele;
import fr.miage.menuswipe.importation.domain.etiquetage.ReponsesEtiquetage;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** L'adaptateur face à un faux laya-serve local, qui rejoue des réponses au format /v1/systemone. */
class EtiqueteurLayaTest {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private final AtomicReference<String> corpsRecu = new AtomicReference<>();
    private final AtomicReference<String> autorisationRecue = new AtomicReference<>();
    private final AtomicReference<String> cheminRecu = new AtomicReference<>();
    private volatile int statut = 200;
    private volatile String reponse = """
            {"model": "laya-rl-agent", "answers": {
              "prix": {"type": "choice", "choice": "3", "confidence": 0.81, "abstention": "passed"},
              "healthy": {"type": "choice", "choice": "1", "confidence": 0.74, "abstention": "passed"}},
             "usage": {}, "routing": {}}
            """;
    private HttpServer serveur;
    private URI base;

    @BeforeEach
    void demarrerFauxLaya() throws IOException {
        serveur = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        serveur.createContext("/", echange -> {
            cheminRecu.set(echange.getRequestURI().getPath());
            autorisationRecue.set(echange.getRequestHeaders().getFirst("Authorization"));
            corpsRecu.set(new String(echange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] corps = reponse.getBytes(StandardCharsets.UTF_8);
            echange.getResponseHeaders().set("Content-Type", "application/json");
            echange.sendResponseHeaders(statut, corps.length);
            try (OutputStream sortie = echange.getResponseBody()) {
                sortie.write(corps);
            }
        });
        serveur.start();
        base = URI.create("http://127.0.0.1:" + serveur.getAddress().getPort());
    }

    @AfterEach
    void arreterFauxLaya() {
        serveur.stop(0);
    }

    private EtiqueteurLaya etiqueteur(Optional<String> cle) {
        return new EtiqueteurLaya(base, cle, "multilingual", 0.6, Duration.ofSeconds(5));
    }

    @Test
    void envoieLaDescriptionLesDeuxQuestionsEtLeSeuil() {
        etiqueteur(Optional.empty()).interroger("Recette : Homard thermidor. Ingrédients : Homard, Beurre.");

        JsonNode envoye = JSON.readTree(corpsRecu.get());
        assertThat(cheminRecu.get()).isEqualTo("/v1/systemone");
        assertThat(envoye.get("state").stringValue())
                .isEqualTo("Recette : Homard thermidor. Ingrédients : Homard, Beurre.");
        assertThat(envoye.get("model").stringValue()).isEqualTo("multilingual");
        assertThat(envoye.get("min_confidence").asDouble()).isEqualTo(0.6);
        assertThat(envoye.get("questions").propertyNames()).containsExactly("prix", "healthy");
        for (JsonNode question : envoye.get("questions").values()) {
            assertThat(question.get("type").stringValue()).isEqualTo("choice");
            assertThat(question.get("instructions").stringValue()).isNotBlank();
            // l'ordre des options fixe la clé renvoyée : 1, 2, 3
            assertThat(question.get("criteria").propertyNames()).containsExactly("1", "2", "3");
        }
        assertThat(autorisationRecue.get()).isNull();
    }

    @Test
    void etiqueteUneRecetteDecriteParSonNomEtSesIngredientsAvecLaRegleDAbstention() {
        reponse = """
                {"model": "laya-rl-agent", "answers": {
                  "prix": {"type": "choice", "choice": "3", "abstention": "passed"},
                  "healthy": {"type": "choice", "choice": "1", "abstention": "abstained"}}}
                """;

        Etiquettes etiquettes = etiqueteur(Optional.empty())
                .etiqueter(new RecetteAEtiqueter("Homard thermidor", List.of("Homard", "Beurre")));

        assertThat(JSON.readTree(corpsRecu.get()).get("state").stringValue())
                .isEqualTo("Recette : Homard thermidor. Ingrédients : Homard, Beurre.");
        assertThat(etiquettes).as("Laya s'abstient sur la santé : niveau inconnu")
                .isEqualTo(new Etiquettes(OptionalInt.of(3), OptionalInt.empty(), Optional.of("laya-multilingual")));
    }

    @Test
    void envoieLaCleDApiQuandElleEstConfiguree() {
        etiqueteur(Optional.of("cle-de-test")).interroger("Recette : Salade.");

        assertThat(autorisationRecue.get()).isEqualTo("Bearer cle-de-test");
    }

    @Test
    void transmetLesChoixDeLayaEtLeNomDuModeleDemande() {
        ReponsesEtiquetage reponses = etiqueteur(Optional.empty()).interroger("Recette : Homard.");

        assertThat(reponses).isEqualTo(new ReponsesEtiquetage("laya-multilingual",
                new ReponseModele(Optional.of("3"), Optional.empty(), false),
                new ReponseModele(Optional.of("1"), Optional.empty(), false)));
    }

    @Test
    void transmetLesSignauxDAbstentionDeLaya() {
        reponse = """
                {"model": "laya-rl-agent", "answers": {
                  "prix": {"type": "choice", "choice": "2", "abstention": "abstained", "low_confidence": true},
                  "healthy": {"type": "choice", "choice": "3", "abstain": true, "prediction_set": ["2", "3"]}}}
                """;

        ReponsesEtiquetage reponses = etiqueteur(Optional.empty()).interroger("Recette : Gratin.");

        assertThat(reponses.modele()).isEqualTo("laya-multilingual");
        assertThat(reponses.prix().abstention()).isTrue();
        assertThat(reponses.healthy()).isEqualTo(
                new ReponseModele(Optional.of("3"), Optional.of(Set.of("2", "3")), true));
    }

    @Test
    void uneReponseNonEvalueeOuSansChoixNeDonneAucunNiveau() {
        reponse = """
                {"model": "multilingual", "answers": {
                  "prix": {"type": "choice", "choice": "1", "abstention": "unevaluated"}}}
                """;

        ReponsesEtiquetage reponses = etiqueteur(Optional.empty()).interroger("Recette : Riz.");

        assertThat(reponses.prix().abstention()).isTrue();
        assertThat(reponses.healthy()).isEqualTo(new ReponseModele(Optional.empty(), Optional.empty(), false));
    }

    @Test
    void uneErreurDeLayaRendLEtiquetageIndisponible() {
        List<Runnable> pannes = new ArrayList<>();
        pannes.add(() -> statut = 500);
        pannes.add(() -> reponse = "pas du JSON");
        pannes.add(() -> reponse = "{\"model\": \"multilingual\"}");
        for (Runnable panne : pannes) {
            statut = 200;
            panne.run();
            assertThatThrownBy(() -> etiqueteur(Optional.empty()).interroger("Recette : Riz."))
                    .isInstanceOf(EtiquetageIndisponibleException.class);
        }
    }

    @Test
    void unLayaInjoignableRendLEtiquetageIndisponible() {
        serveur.stop(0);

        assertThatThrownBy(() -> etiqueteur(Optional.empty()).interroger("Recette : Riz."))
                .isInstanceOf(EtiquetageIndisponibleException.class);
    }

    @Test
    void refuseUnSeuilDeConfianceHorsDeZeroUn() {
        assertThatThrownBy(() -> new EtiqueteurLaya(base, Optional.empty(), "multilingual", 1.5, Duration.ofSeconds(1)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
