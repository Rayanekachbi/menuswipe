package fr.miage.menuswipe.menu.adapter.in.web;

import com.fasterxml.jackson.annotation.JsonInclude;
import fr.miage.menuswipe.menu.domain.LigneCourses;
import fr.miage.menuswipe.menu.domain.ListeCourses;
import fr.miage.menuswipe.menu.domain.QuantiteLisible;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/** Liste de courses du menu enregistré, recalculée à chaque appel. */
record ListeCoursesDto(int nombrePersonnes,
                       @Schema(description = "Somme des fractions de paquet non utilisées") double restes,
                       List<LigneCoursesDto> lignes) {

    /**
     * Les champs de paquet sont absents pour un ingrédient qui s'achète à la quantité exacte. La quantité est celle
     * à lire : des cuillères ou des pincées qui atteignent 5 c. à café sont converties en grammes ou en millilitres.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    record LigneCoursesDto(long ingredientId, String nom,
                           @Schema(description = "G, ML, PIECE, PINCEE, CUILLERE_CAFE ou CUILLERE_SOUPE")
                           String unite,
                           long quantite, Integer taillePaquet, Long nombrePaquets, Long reste) {

        static LigneCoursesDto depuis(LigneCourses ligne) {
            boolean enPaquets = ligne.ingredient().taillePaquet().isPresent();
            QuantiteLisible lisible = ligne.quantiteLisible();
            return new LigneCoursesDto(ligne.ingredient().id(), ligne.ingredient().nom(),
                    lisible.unite().name(), lisible.valeur(),
                    enPaquets ? ligne.ingredient().taillePaquet().getAsInt() : null,
                    enPaquets ? ligne.nombrePaquets().getAsLong() : null,
                    enPaquets ? ligne.reste() : null);
        }
    }

    static ListeCoursesDto depuis(ListeCourses liste) {
        return new ListeCoursesDto(liste.nombrePersonnes(), liste.restes(),
                liste.lignes().stream().map(LigneCoursesDto::depuis).toList());
    }
}
