package fr.miage.menuswipe.menu.domain;

/** Achat d'une quantité en paquets entiers, et part du dernier paquet qui reste inutilisée. */
final class Paquets {

    private Paquets() {
    }

    static long nombrePaquets(long quantite, int taillePaquet) {
        return Math.ceilDiv(quantite, taillePaquet);
    }

    static long reste(long quantite, int taillePaquet) {
        return nombrePaquets(quantite, taillePaquet) * taillePaquet - quantite;
    }

    /** Reste rapporté à la taille du paquet, dans [0 ; 1[ : comparable entre grammes, millilitres et pièces. */
    static double fractionRestante(long quantite, int taillePaquet) {
        return (double) reste(quantite, taillePaquet) / taillePaquet;
    }
}
