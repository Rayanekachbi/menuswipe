package fr.miage.menuswipe.flux.application.port.out;

public interface GenerateurIdentifiantsPropositions {

    /**
     * Réserve un identifiant unique compatible
     * avec la colonne SQL proposition.id.
     */
    String prochainIdentifiant();
}