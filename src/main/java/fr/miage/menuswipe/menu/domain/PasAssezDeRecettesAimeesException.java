package fr.miage.menuswipe.menu.domain;

/** L'utilisateur n'a pas encore aimé assez de recettes pour qu'un menu repose sur ses goûts. */
public class PasAssezDeRecettesAimeesException extends RuntimeException {

    private final int nombreAimees;
    private final int seuil;

    public PasAssezDeRecettesAimeesException(int nombreAimees, int seuil) {
        super("Il faut aimer au moins " + seuil + " recettes pour générer un menu ("
                + nombreAimees + " pour l'instant) : continuez à swiper.");
        this.nombreAimees = nombreAimees;
        this.seuil = seuil;
    }

    public int nombreAimees() {
        return nombreAimees;
    }

    public int seuil() {
        return seuil;
    }
}
