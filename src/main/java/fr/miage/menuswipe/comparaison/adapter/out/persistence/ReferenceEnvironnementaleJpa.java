package fr.miage.menuswipe.comparaison.adapter.out.persistence;

import fr.miage.menuswipe.comparaison.application.port.out.LireReferencesEnvironnementales;
import fr.miage.menuswipe.comparaison.domain.CalculateurSaison;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Month;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.hibernate.annotations.Immutable;

@Entity(name = "ReferenceEnvironnementale")
@Table(name = "comparaison_reference")
@Immutable
class ReferenceEnvironnementaleJpa {

    @Id
    @Column(name = "ingredient_id")
    private Long ingredientId;

    @Column(name = "facteur_kg_co2e_par_kg", precision = 24, scale = 12)
    private BigDecimal facteur;

    @Column(name = "grammes_par_ml", precision = 24, scale = 12)
    private BigDecimal grammesParMl;

    @Column(name = "grammes_par_piece", precision = 24, scale = 12)
    private BigDecimal grammesParPiece;

    @Column(name = "statut_saison", nullable = false, length = 20)
    private String statutSaison;

    @Column(name = "source_carbone", nullable = false, columnDefinition = "text")
    private String sourceCarbone;

    @Column(name = "source_conversion", nullable = false, columnDefinition = "text")
    private String sourceConversion;

    @Column(name = "source_saison", nullable = false, columnDefinition = "text")
    private String sourceSaison;

    @ElementCollection
    @CollectionTable(
            name = "comparaison_mois_saison",
            joinColumns = @JoinColumn(name = "ingredient_id"))
    @Column(name = "mois", nullable = false)
    private Set<Integer> moisDeSaison = new HashSet<>();

    protected ReferenceEnvironnementaleJpa() {
        // Constructeur requis par JPA.
    }

    Long getIngredientId() {
        return ingredientId;
    }

    LireReferencesEnvironnementales.Reference versReference() {
        Set<Month> mois = moisDeSaison.stream()
                .map(Month::of)
                .collect(Collectors.toSet());

        var saison = new CalculateurSaison.Ingredient(
                ingredientId,
                CalculateurSaison.StatutIngredient.valueOf(statutSaison),
                mois);

        return new LireReferencesEnvironnementales.Reference(
                Optional.ofNullable(facteur),
                Optional.ofNullable(grammesParMl),
                Optional.ofNullable(grammesParPiece),
                saison,
                sourceCarbone,
                sourceConversion,
                sourceSaison);
    }
}