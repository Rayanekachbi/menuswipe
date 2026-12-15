-- F3 : références de démonstration vérifiées le 07/12/2026.
-- Les ingrédients génériques sont associés à des produits représentatifs.
-- Les masses sont des hypothèses de calibre, pas des pesées des recettes.

INSERT INTO comparaison_reference
    (ingredient_id, facteur_kg_co2e_par_kg, statut_saison,
     source_carbone, source_saison)
SELECT i.id, v.facteur, v.statut,
    CASE WHEN v.code_agb = '' THEN 'Correspondance carbone non validee au 07/12/2026'
         ELSE 'AGRIBALYSE v3.2; AGB=' || v.code_agb || '; ' || v.produit
              || '; kg CO2e/kg; consulte le 07/12/2026; '
              || 'https://data.ademe.fr/data-fair/api/v1/datasets/agribalyse-31-synthese'
    END,
    CASE WHEN v.statut = 'DOCUMENTE'
         THEN 'ADEME 011910, septembre 2022; France; frais; '
              || 'Champignons=Paris; Salade=laitue; '
              || 'https://librairie.ademe.fr/index.php?controller=attachment&id_attachment=6732'
         WHEN v.statut = 'INCONNU'
         THEN 'Calendrier non renseigne pour cet ingredient'
         ELSE 'Perimetre F3 : hors fruits et legumes frais'
    END
FROM (VALUES
    ('Pâtes', 'G', '9810', 1.98, 'Pâtes sèches standard, crues', 'NON_APPLICABLE'),
    ('Crème fraîche', 'ML', '19410', 3.83, 'Crème de lait, 30% MG, épaisse, rayon frais', 'NON_APPLICABLE'),
    ('Lardons', 'G', '28501', 7.12, 'Lardon nature, cru', 'NON_APPLICABLE'),
    ('Fromage râpé', 'G', '12118', 6.31, 'Emmental ou emmenthal râpé', 'NON_APPLICABLE'),
    ('Œuf', 'PIECE', '22000', 1.88, 'Oeuf, cru', 'NON_APPLICABLE'),
    ('Oignon', 'PIECE', '20034', 0.421, 'Oignon, cru', 'DOCUMENTE'),
    ('Ail', 'PIECE', '11000', 0.383, 'Ail, cru', 'DOCUMENTE'),
    ('Tomate', 'PIECE', '20047_1', 0.75, 'Tomate, crue', 'DOCUMENTE'),
    ('Riz', 'G', '9100', 2.01, 'Riz blanc, cru', 'NON_APPLICABLE'),
    ('Poulet', 'G', '36017', 5.58, 'Poulet, filet, sans peau, cru', 'NON_APPLICABLE'),
    ('Lait', 'ML', '19041', 1.27, 'Lait demi-écrémé, UHT', 'NON_APPLICABLE'),
    ('Beurre', 'G', '16400', 7.94, 'Beurre à 82% MG, doux', 'NON_APPLICABLE'),
    ('Farine', 'G', '9436', 0.791, 'Farine de blé tendre ou froment T55 (pour pains)', 'NON_APPLICABLE'),
    ('Pomme de terre', 'G', '4008', 0.788, 'Pomme de terre, sans peau, crue', 'INCONNU'),
    ('Champignons', 'G', '', NULL, '', 'DOCUMENTE'),
    ('Courgette', 'PIECE', '20020', 0.498, 'Courgette, pulpe et peau, crue', 'DOCUMENTE'),
    ('Poivron', 'PIECE', '20087', 0.715, 'Poivron rouge, cru', 'DOCUMENTE'),
    ('Pois chiches', 'G', '20532', 2.2, 'Pois chiche, appertisé, égoutté', 'NON_APPLICABLE'),
    ('Lait de coco', 'ML', '18041', 0.682, 'Lait de coco ou Crème de coco', 'NON_APPLICABLE'),
    ('Thon', 'G', '26039', 5.88, 'Thon, au naturel, appertisé, égoutté', 'NON_APPLICABLE'),
    ('Salade', 'PIECE', '20031', 0.868, 'Laitue, crue', 'DOCUMENTE'),
    ('Jambon', 'G', '28925', 7.65, 'Jambon cuit, de Paris, découenné dégraissé', 'NON_APPLICABLE'),
    ('Mozzarella', 'G', '19590', 4.77, 'Mozzarella au lait de vache', 'NON_APPLICABLE'),
    ('Pain de mie', 'G', '7200', 1.55, 'Pain de mie, courant', 'NON_APPLICABLE'),
    ('Carotte', 'PIECE', '20009', 0.396, 'Carotte, crue', 'DOCUMENTE'),
    ('Lentilles', 'G', '20504', 0.581, 'Lentille, sèche', 'NON_APPLICABLE'),
    ('Bœuf haché', 'G', '6254', 35.7, 'Bœuf, steak haché 15% MG, cru', 'NON_APPLICABLE'),
    ('Haricots rouges', 'G', '20524', 1.45, 'Haricot rouge, appertisé, égoutté', 'NON_APPLICABLE'),
    ('Tortillas', 'PIECE', '7815_1', 1.24, 'Tortilla souple (à garnir), à base de blé', 'NON_APPLICABLE'),
    ('Pain à burger', 'PIECE', '7259', 1.81, 'Pain pour hamburger ou hot dog (bun), préemballé', 'NON_APPLICABLE'),
    ('Cheddar', 'G', '12726', 6.65, 'Cheddar', 'NON_APPLICABLE'),
    ('Saumon', 'G', '26036', 5.55, 'Saumon, cru, élevage', 'NON_APPLICABLE'),
    ('Épinards', 'G', '20059', 0.423, 'Épinard, cru', 'DOCUMENTE'),
    ('Ricotta', 'G', '', NULL, '', 'NON_APPLICABLE'),
    ('Semoule', 'G', '9681', 1.48, 'Couscous (semoule de blé dur roulée précuite à la vapeur), crue', 'NON_APPLICABLE'),
    ('Concombre', 'PIECE', '20019', 0.512, 'Concombre, pulpe et peau, cru', 'DOCUMENTE'),
    ('Citron', 'PIECE', '13009', 0.764, 'Citron, pulpe, cru', 'DOCUMENTE'),
    ('Feta', 'G', '12061', 6.37, 'Feta de brebis', 'NON_APPLICABLE'),
    ('Chorizo', 'G', '30316', 7.33, 'Chorizo supérieur, doux ou fort, type saucisse sèche', 'NON_APPLICABLE'),
    ('Pâte feuilletée', 'PIECE', '23424', 3.93, 'Pâte feuilletée pur beurre, crue', 'NON_APPLICABLE')
) AS v (nom, unite, code_agb, facteur, produit, statut)
JOIN ingredient i ON i.nom = v.nom AND i.unite = v.unite
WHERE NOT EXISTS (
    SELECT 1 FROM comparaison_reference r WHERE r.ingredient_id = i.id
);

-- Conversions : Fichier canadien sur les elements nutritifs, fiches 2015.
-- Masses de portion comestible. Les liens precis sont conserves par ingredient.
-- Creme fraiche, lait de coco, tortillas et pate feuilletee :
-- conversion non validee, donc NULL et carbone de la recette indisponible.
UPDATE comparaison_reference r
SET grammes_par_ml = CASE WHEN v.unite = 'ML' THEN v.masse ELSE NULL END,
    grammes_par_piece = CASE WHEN v.unite = 'PIECE' THEN v.masse ELSE NULL END,
    source_conversion = 'Sante Canada, FCEN 2015; hypothese : ' || v.hypothese
        || '; consulte le 07/12/2026; '
        || 'https://aliments-nutrition.canada.ca/cnf-fce/serving-portion?id=' || v.code_fcen
FROM (SELECT i.id AS ingredient_id, donnees.*
      FROM (VALUES
    ('Œuf', 'PIECE', 46.4, '125', 'oeuf moyen, partie comestible'),
    ('Oignon', 'PIECE', 150, '2401', 'gros oignon, partie comestible'),
    ('Ail', 'PIECE', 3, '2394', 'une gousse, pas une tete'),
    ('Tomate', 'PIECE', 123, '2460', 'tomate moyenne'),
    ('Lait', 'ML', 1.031, '61', '103.1 g / 100 ml; lait 2% MG, approximation pour le demi-ecreme'),
    ('Courgette', 'PIECE', 196, '2225', 'courgette moyenne'),
    ('Poivron', 'PIECE', 119, '2484', 'poivron rouge moyen'),
    ('Salade', 'PIECE', 163, '2115', 'laitue Boston entiere, partie comestible'),
    ('Carotte', 'PIECE', 61, '2380', 'carotte moyenne'),
    ('Pain à burger', 'PIECE', 42, '3985', 'pain hamburger nature'),
    ('Concombre', 'PIECE', 301, '2363', 'concombre de 21 cm'),
    ('Citron', 'PIECE', 58, '1587', 'citron moyen sans peau; pulpe, pas seulement jus')
) AS donnees (nom, unite, masse, code_fcen, hypothese)
      JOIN ingredient i ON i.nom = donnees.nom AND i.unite = donnees.unite
) AS v
WHERE r.ingredient_id = v.ingredient_id
  AND r.grammes_par_ml IS NULL AND r.grammes_par_piece IS NULL
  AND r.source_conversion = '';

-- Mois transcrits du calendrier ADEME 011910 de septembre 2022.
-- Aucune ligne = aucun mois documente ; le statut reste la reference
-- pour distinguer INCONNU, NON_APPLICABLE et DOCUMENTE.
INSERT INTO comparaison_mois_saison (ingredient_id, mois)
SELECT i.id, m.mois
FROM (VALUES
    ('Oignon', 1, 4),
    ('Oignon', 9, 12),
    ('Ail', 7, 12),
    ('Tomate', 6, 9),
    ('Champignons', 1, 12),
    ('Courgette', 5, 10),
    ('Poivron', 6, 9),
    ('Salade', 4, 10),
    ('Carotte', 1, 3),
    ('Carotte', 9, 12),
    ('Épinards', 1, 5),
    ('Épinards', 9, 12),
    ('Concombre', 5, 10),
    ('Citron', 1, 2),
    ('Citron', 11, 12)
) AS s (nom, debut, fin)
JOIN ingredient i ON i.nom = s.nom
JOIN comparaison_reference r ON r.ingredient_id = i.id AND r.statut_saison = 'DOCUMENTE'
CROSS JOIN (VALUES (1), (2), (3), (4), (5), (6), (7), (8), (9), (10), (11), (12)) AS m (mois)
WHERE m.mois BETWEEN s.debut AND s.fin
  AND NOT EXISTS (
      SELECT 1 FROM comparaison_mois_saison existant
      WHERE existant.ingredient_id = i.id AND existant.mois = m.mois
  );