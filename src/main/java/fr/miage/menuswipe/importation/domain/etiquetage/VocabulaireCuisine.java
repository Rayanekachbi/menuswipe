package fr.miage.menuswipe.importation.domain.etiquetage;

import static fr.miage.menuswipe.importation.domain.etiquetage.FamilleIngredients.SANS_EXCLUSION;

/**
 * Listes fermées des règles d'étiquetage, en mots simplifiés (minuscules, sans accents), au singulier.
 *
 * <p>Elles viennent des 250 recettes importées de Marmiton, 750g et Cuisine AZ : un ingrédient absent d'une liste
 * n'est simplement pas reconnu, on complète la liste.
 */
final class VocabulaireCuisine {

    /** Un bouillon, un fond, une graisse ou une version végétale ne font pas de l'ingrédient une viande. */
    private static final String PAS_UNE_PROTEINE = "bouillons?|fonds?|fumets?|jus|graisses?|sauces?|cubes?"
            + "|vegetale?s?|vegetaux|vegetariens?|vegetariennes?|vegan|veganes?|veggie|soja|tofu|seitan|tempeh";
    private static final String PAS_GRAS = "allegee?s?|fromages? blancs?";
    /** Une fondue de légumes n'est pas une fondue savoyarde. */
    private static final String PAS_UN_PLAT_GOURMAND = "fondues? de (?:poireaux|legumes|tomates|oignons|endives"
            + "|echalotes|epinards|courgettes|carottes|choux|poivrons)";

    /** Viande rouge, porc, charcuterie et gibier : ce qui rend un plat plus cher et l'empêche d'être healthy. */
    static final FamilleIngredients VIANDE = FamilleIngredients.de(PAS_UNE_PROTEINE,
            "boeuf", "veau", "agneau", "porc", "mouton", "gigot", "entrecote", "steak", "bavette", "rumsteck",
            "rumsteak", "paleron", "joue", "jarret", "viande", "lardon", "lard", "jambon", "bacon", "chorizo",
            "saucisse", "saucisson", "merguez", "chipolata", "pancetta", "coppa", "rillette", "boudin", "andouille",
            "andouillette", "salami", "mortadelle", "speck", "prosciutto", "cervelas", "sanglier", "chevreuil",
            "cerf", "biche", "lapin", "langue", "tripe", "rognon", "kefta", "echine", "travers", "filet mignon",
            "rosbif", "rosbeef", "tournedos", "onglet", "hampe", "faux filet", "aloyau", "macreuse", "cotelette",
            "poitrine fumee");

    static final FamilleIngredients POISSON_OU_VOLAILLE = FamilleIngredients.de(PAS_UNE_PROTEINE,
            "poulet", "dinde", "canard", "magret", "pintade", "caille", "chapon", "coquelet", "volaille", "oie",
            "pigeon", "faisan", "perdreau", "perdrix", "saumon", "cabillaud", "thon", "colin", "lieu", "merlu",
            "merlan", "dorade", "daurade", "bar", "truite", "sardine", "maquereau", "hareng", "sole", "raie",
            "lotte", "roussette", "rouget", "turbot", "fletan", "espadon", "tilapia", "panga", "sandre", "brochet",
            "perche", "poisson", "crevette", "gambas", "moule", "saint jacques", "calamar", "encornet", "seiche",
            "poulpe", "homard", "langouste", "langoustine", "crabe", "huitre", "palourde", "bulot", "anchois",
            "haddock", "eglefin", "surimi", "fruits de mer");

    /** Produits chers : une recette qui en contient un est $$$, même végétarienne (truffe, morilles). */
    static final FamilleIngredients LUXE = FamilleIngredients.de(SANS_EXCLUSION,
            "foie gras", "homard", "langouste", "langoustine", "saint jacques", "truffe", "morille", "caviar",
            "cote de boeuf", "filet de boeuf", "tournedos", "chateaubriand", "wagyu", "magret", "chapon", "gibier",
            "chevreuil", "sanglier", "cerf", "biche", "faisan", "perdreau", "perdrix", "pigeon", "ris de veau");

    /** Matières grasses, fromages, charcuterie grasse et pâtes feuilletées ou brisées. */
    static final FamilleIngredients GRAS = FamilleIngredients.de(PAS_GRAS,
            "beurre", "creme", "fromage", "emmental", "gruyere", "comte", "parmesan", "mozzarella", "burrata",
            "reblochon", "raclette", "mont d or", "cheddar", "chevre", "roquefort", "gorgonzola", "camembert",
            "brie", "mascarpone", "ricotta", "beaufort", "morbier", "tomme", "abondance", "munster", "maroilles",
            "feta", "fourme", "bleu", "cancoillotte", "cantal", "saint nectaire", "pecorino", "lardon", "lard",
            "bacon", "saucisse", "saucisson", "chorizo", "pancetta", "pate feuilletee", "pate brisee", "mayonnaise",
            "friture", "frite", "saindoux", "graisse");

    /**
     * Assaisonnements, matières et liquides de cuisson : ils ne rendent pas un plat plus varié, et ne comptent
     * donc pas parmi les ingrédients principaux.
     */
    static final FamilleIngredients ASSAISONNEMENT = FamilleIngredients.de(SANS_EXCLUSION,
            "sel", "poivre", "eau", "huile", "beurre", "graisse", "saindoux", "vinaigre", "sucre", "vin", "ail",
            "moutarde", "farine", "chapelure", "concentre", "zeste", "levure", "bicarbonate", "maizena", "fecule",
            "bouillon", "fond", "fumet", "cube", "epice", "quatre epices", "herbe", "bouquet garni", "thym",
            "laurier", "romarin", "persil", "ciboulette", "basilic", "menthe", "aneth", "estragon", "origan",
            "sauge", "cerfeuil", "coriandre", "cumin", "curry", "paprika", "curcuma", "cannelle", "muscade",
            "piment", "gingembre", "cardamome", "girofle", "badiane", "anis", "safran", "ras el hanout", "vanille",
            "sauce soja", "nuoc mam", "tabasco", "worcestershire");

    /** Noms de plats riches ou de restauration rapide, lus dans le nom de la recette. */
    static final FamilleIngredients PLAT_GOURMAND = FamilleIngredients.de(PAS_UN_PLAT_GOURMAND,
            "burger", "hamburger", "cheeseburger", "pizza", "tacos", "kebab", "croque", "hot dog", "frite",
            "nugget", "panini", "quesadilla", "fish (?:and )?chip", "fondue", "raclette", "tartiflette",
            "croziflette", "reblochonnade", "gratin", "friand", "beignet", "aligot", "truffade", "poutine",
            "cordon bleu", "croquette", "tempura", "carbonara", "flammekueche", "tarte flambee", "mac and cheese");

    private VocabulaireCuisine() {
    }
}
