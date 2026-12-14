package fr.miage.menuswipe.importation.domain.etiquetage;

import static org.assertj.core.api.Assertions.assertThat;

import fr.miage.menuswipe.catalogue.domain.Etiquettes;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ReglesAbstentionTest {

    @Test
    void unChoixSansHesitationDonneLeNiveau() {
        assertThat(ReglesAbstention.niveau(reponse("3", null, false))).hasValue(3);
        assertThat(ReglesAbstention.niveau(reponse("1", Set.of("1"), false))).hasValue(1);
    }

    @Test
    void uneAbstentionLaisseLeNiveauInconnu() {
        assertThat(ReglesAbstention.niveau(reponse("3", null, true))).isEmpty();
        assertThat(ReglesAbstention.niveau(new ReponseModele(Optional.empty(), Optional.empty(), false))).isEmpty();
    }

    @Test
    void uneHesitationLaisseLeNiveauInconnu() {
        assertThat(ReglesAbstention.niveau(reponse("3", Set.of("2", "3"), false))).isEmpty();
        assertThat(ReglesAbstention.niveau(reponse("3", Set.of(), false))).isEmpty();
        assertThat(ReglesAbstention.niveau(reponse("3", Set.of("2"), false))).isEmpty();
    }

    @Test
    void unChoixHorsDesNiveauxEstIgnore() {
        assertThat(ReglesAbstention.niveau(reponse("4", null, false))).isEmpty();
        assertThat(ReglesAbstention.niveau(reponse("cher", null, false))).isEmpty();
    }

    @Test
    void leModeleEstNoteMemeQuandIlSAbstient() {
        Etiquettes etiquettes = ReglesAbstention.etiquettes(new ReponsesEtiquetage("laya-multilingual",
                reponse("3", null, false), reponse("2", null, true)));

        assertThat(etiquettes).isEqualTo(
                new Etiquettes(OptionalInt.of(3), OptionalInt.empty(), Optional.of("laya-multilingual")));
    }

    private static ReponseModele reponse(String choix, Set<String> ensemble, boolean abstention) {
        return new ReponseModele(Optional.of(choix), Optional.ofNullable(ensemble), abstention);
    }
}
