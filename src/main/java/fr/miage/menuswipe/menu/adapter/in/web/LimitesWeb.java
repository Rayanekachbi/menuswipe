package fr.miage.menuswipe.menu.adapter.in.web;

/** Bornes propres à l'API, en plus des règles du domaine. */
final class LimitesWeb {

    /**
     * Borne de bon sens sur une saisie libre : sans elle, une valeur absurde ferait déborder le calcul exact des
     * quantités (erreur 500 au lieu d'un refus 400).
     */
    static final int NOMBRE_PERSONNES_MAX = 50;

    private LimitesWeb() {
    }
}
