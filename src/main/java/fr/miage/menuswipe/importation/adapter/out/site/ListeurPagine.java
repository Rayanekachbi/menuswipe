package fr.miage.menuswipe.importation.adapter.out.site;

import fr.miage.menuswipe.importation.application.port.out.LecteurPage;
import fr.miage.menuswipe.importation.application.port.out.ListeurRecettes;
import fr.miage.menuswipe.importation.domain.PageIndisponibleException;
import java.net.URI;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.SequencedSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Liste des recettes d'un site, lue page après page, dans l'ordre du site.
 *
 * <p>Une page de liste contient aussi des liens de gabarit (recettes mises en avant, barre latérale), répétés
 * sur chaque page. Les liens présents à la fois sur les pages 1 et 2 sont donc écartés : ce ne sont pas
 * des éléments de la liste.
 */
abstract class ListeurPagine implements ListeurRecettes {

    /** Garde-fou : la liste s'arrête aussi d'elle-même dès qu'une page n'apporte aucune recette nouvelle. */
    static final int PAGES_MAX = 40;

    private static final Pattern LIEN = Pattern.compile("href\\s*=\\s*[\"']([^\"'#\\s]+)", Pattern.CASE_INSENSITIVE);

    private final LecteurPage lecteur;

    protected ListeurPagine(LecteurPage lecteur) {
        this.lecteur = Objects.requireNonNull(lecteur);
    }

    /** Adresse de la page {@code numero} de la liste (à partir de 1), vide après la dernière. */
    protected abstract Optional<String> page(int numero);

    /** Forme exacte d'une adresse de recette du site, sans requête ni fragment. */
    protected abstract Pattern adresseRecette();

    @Override
    public List<String> lister(int debut, int nombre) {
        if (debut < 0 || nombre < 0) {
            throw new IllegalArgumentException("Le rang de départ et le nombre de recettes doivent être positifs.");
        }
        int voulues = Math.addExact(debut, nombre);
        // la page 1 doit se lire : sinon le site est indisponible et l'import échoue
        List<String> premiere = recettesDeLaPage(1).orElse(List.of());
        List<String> deuxieme = recettesDeLaPage(2).orElse(List.of());
        Set<String> gabarit = new HashSet<>(premiere);
        gabarit.retainAll(deuxieme);

        SequencedSet<String> recettes = new LinkedHashSet<>();
        ajouterHorsGabarit(premiere, gabarit, recettes);
        boolean nouvelles = ajouterHorsGabarit(deuxieme, gabarit, recettes);
        for (int numero = 3; nouvelles && numero <= PAGES_MAX && recettes.size() < voulues; numero++) {
            nouvelles = recettesDeLaPage(numero)
                    .map(liens -> ajouterHorsGabarit(liens, gabarit, recettes))
                    .orElse(false);
        }
        return recettes.stream().skip(debut).limit(nombre).toList();
    }

    /**
     * Après la page 1, une page illisible marque la fin de la liste (un site répond souvent 404 après
     * la dernière page) ; on rend ce qu'on a, et le curseur n'avance que d'autant.
     */
    private Optional<List<String>> recettesDeLaPage(int numero) {
        Optional<String> adresse = page(numero);
        if (adresse.isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.of(liensRecettes(adresse.get(), lecteur.lire(adresse.get())));
        } catch (PageIndisponibleException e) {
            if (numero == 1) {
                throw e;
            }
            return Optional.empty();
        }
    }

    private List<String> liensRecettes(String adressePage, String html) {
        URI base = URI.create(adressePage);
        SequencedSet<String> liens = new LinkedHashSet<>();
        Matcher lien = LIEN.matcher(html);
        while (lien.find()) {
            absolue(base, lien.group(1))
                    .filter(adresse -> adresseRecette().matcher(adresse).matches())
                    .ifPresent(liens::add);
        }
        return List.copyOf(liens);
    }

    /** Adresse absolue sans requête ni fragment : un même lien écrit de deux façons n'est compté qu'une fois. */
    private static Optional<String> absolue(URI base, String lien) {
        try {
            URI cible = base.resolve(lien);
            if (cible.getScheme() == null || cible.getHost() == null) {
                return Optional.empty();
            }
            return Optional.of(cible.getScheme() + "://" + cible.getHost() + cible.getRawPath());
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    /** @return vrai si la page a apporté au moins une recette nouvelle */
    private static boolean ajouterHorsGabarit(List<String> liens, Set<String> gabarit, Set<String> recettes) {
        boolean nouvelle = false;
        for (String lien : liens) {
            if (!gabarit.contains(lien)) {
                nouvelle |= recettes.add(lien);
            }
        }
        return nouvelle;
    }
}
