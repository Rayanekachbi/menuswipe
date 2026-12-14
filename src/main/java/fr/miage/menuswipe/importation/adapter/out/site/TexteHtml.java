package fr.miage.menuswipe.importation.adapter.out.site;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Texte brut d'un fragment HTML : balises retirées, entités décodées, blancs réduits à une espace. */
final class TexteHtml {

    private static final Pattern BALISE = Pattern.compile("<[^>]*>");
    private static final Pattern ENTITE =
            Pattern.compile("&(?:#(\\d{1,7})|#[xX]([0-9a-fA-F]{1,6})|([a-zA-Z][a-zA-Z0-9]{1,31}));");
    private static final Pattern BLANCS = Pattern.compile("[\\s\\u00A0]+");

    /** Les entités nommées rencontrées dans les recettes françaises ; une entité inconnue est laissée telle quelle. */
    private static final Map<String, String> ENTITES_NOMMEES = Map.ofEntries(
            Map.entry("amp", "&"), Map.entry("lt", "<"), Map.entry("gt", ">"), Map.entry("quot", "\""),
            Map.entry("apos", "'"), Map.entry("nbsp", " "), Map.entry("rsquo", "’"), Map.entry("lsquo", "‘"),
            Map.entry("laquo", "«"), Map.entry("raquo", "»"), Map.entry("hellip", "…"), Map.entry("deg", "°"),
            Map.entry("frac12", "½"), Map.entry("frac14", "¼"), Map.entry("frac34", "¾"), Map.entry("times", "×"),
            Map.entry("ndash", "–"), Map.entry("mdash", "—"), Map.entry("eacute", "é"), Map.entry("egrave", "è"),
            Map.entry("ecirc", "ê"), Map.entry("euml", "ë"), Map.entry("agrave", "à"), Map.entry("acirc", "â"),
            Map.entry("ccedil", "ç"), Map.entry("icirc", "î"), Map.entry("iuml", "ï"), Map.entry("ocirc", "ô"),
            Map.entry("ugrave", "ù"), Map.entry("ucirc", "û"), Map.entry("uuml", "ü"), Map.entry("oelig", "œ"),
            Map.entry("aelig", "æ"), Map.entry("Eacute", "É"), Map.entry("Egrave", "È"), Map.entry("Agrave", "À"),
            Map.entry("Ccedil", "Ç"), Map.entry("OElig", "Œ"));

    private TexteHtml() {
    }

    static String enTexte(String fragment) {
        String sansBalise = BALISE.matcher(fragment).replaceAll(" ");
        return BLANCS.matcher(decoderEntites(sansBalise)).replaceAll(" ").strip();
    }

    private static String decoderEntites(String texte) {
        return ENTITE.matcher(texte).replaceAll(entite -> Matcher.quoteReplacement(decoder(entite.group(),
                entite.group(1), entite.group(2), entite.group(3))));
    }

    private static String decoder(String brute, String decimal, String hexadecimal, String nom) {
        if (nom != null) {
            return ENTITES_NOMMEES.getOrDefault(nom, brute);
        }
        int point = decimal != null ? Integer.parseInt(decimal) : Integer.parseInt(hexadecimal, 16);
        return point > 0 && Character.isValidCodePoint(point) ? Character.toString(point) : brute;
    }
}
