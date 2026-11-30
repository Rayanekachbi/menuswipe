package fr.miage.menuswipe.menu.domain;

/**
 * Stratégie de composition d'un menu. Toute implémentation renvoie un menu de score maximal ;
 * la recherche exhaustive des tests sert de référence au branch-and-bound.
 */
public interface ComposeurMenu {

    PropositionMenu composer(ProblemeComposition probleme);
}
