-- Jeu de démonstration, chargé par le profil demo (h2,demo ou demo).
-- Idempotent : chaque insertion vérifie l'absence de la ligne, la migration peut être rejouée.
-- Les recettes sont inventées (source DEMO) ; les quantités sont pour le nombre de portions indiqué.
-- Les deux premières recettes reprennent l'exemple de la fiche F1 : lienSemaine(gratin | carbonara) = 2/3.

INSERT INTO utilisateur (nom, nb_personnes)
SELECT 'Utilisateur démo', 2
WHERE NOT EXISTS (SELECT 1 FROM utilisateur WHERE nom = 'Utilisateur démo');

-- l'ordre d'insertion fixe l'ordre des identifiants, donc des cases du vecteur de F1
INSERT INTO ingredient (nom, unite, taille_paquet)
SELECT v.nom, v.unite, v.taille_paquet
FROM (VALUES
    ('Pâtes',           'G',     500),
    ('Crème fraîche',   'ML',    200),
    ('Lardons',         'G',     200),
    ('Fromage râpé',    'G',     200),
    ('Œuf',             'PIECE', 6),
    ('Oignon',          'PIECE', NULL),
    ('Ail',             'PIECE', NULL),
    ('Tomate',          'PIECE', NULL),
    ('Riz',             'G',     1000),
    ('Poulet',          'G',     500),
    ('Lait',            'ML',    1000),
    ('Beurre',          'G',     250),
    ('Farine',          'G',     1000),
    ('Pomme de terre',  'G',     2500),
    ('Champignons',     'G',     250),
    ('Courgette',       'PIECE', NULL),
    ('Poivron',         'PIECE', NULL),
    ('Pois chiches',    'G',     400),
    ('Lait de coco',    'ML',    400),
    ('Thon',            'G',     140),
    ('Salade',          'PIECE', NULL),
    ('Jambon',          'G',     160),
    ('Mozzarella',      'G',     125),
    ('Pain de mie',     'G',     500)
) AS v (nom, unite, taille_paquet)
WHERE NOT EXISTS (SELECT 1 FROM ingredient i WHERE i.nom = v.nom);

INSERT INTO recette (nom, portions, source, url)
SELECT v.nom, v.portions, 'DEMO', NULL
FROM (VALUES
    ('Pâtes carbonara',               4),
    ('Gratin de pâtes',               4),
    ('Omelette aux champignons',      2),
    ('Curry de pois chiches',         4),
    ('Poulet au riz',                 4),
    ('Gratin dauphinois',             4),
    ('Ratatouille',                   4),
    ('Salade de thon',                2),
    ('Crêpes',                        4),
    ('Quiche lorraine',               4),
    ('Croque-monsieur',               2),
    ('Pizza margherita',              2),
    ('Risotto aux champignons',       4),
    ('Poêlée de courgettes au poulet', 2)
) AS v (nom, portions)
WHERE NOT EXISTS (SELECT 1 FROM recette r WHERE r.source = 'DEMO' AND r.nom = v.nom);

INSERT INTO recette_ingredient (recette_id, ingredient_id, quantite)
SELECT r.id, i.id, v.quantite
FROM (VALUES
    ('Pâtes carbonara',               'Pâtes',          400),
    ('Pâtes carbonara',               'Crème fraîche',  200),
    ('Pâtes carbonara',               'Lardons',        200),
    ('Gratin de pâtes',               'Pâtes',          400),
    ('Gratin de pâtes',               'Crème fraîche',  200),
    ('Gratin de pâtes',               'Fromage râpé',   150),
    ('Omelette aux champignons',      'Œuf',            4),
    ('Omelette aux champignons',      'Champignons',    150),
    ('Omelette aux champignons',      'Beurre',         10),
    ('Curry de pois chiches',         'Pois chiches',   400),
    ('Curry de pois chiches',         'Lait de coco',   400),
    ('Curry de pois chiches',         'Oignon',         1),
    ('Curry de pois chiches',         'Tomate',         2),
    ('Curry de pois chiches',         'Riz',            300),
    ('Poulet au riz',                 'Poulet',         500),
    ('Poulet au riz',                 'Riz',            300),
    ('Poulet au riz',                 'Oignon',         1),
    ('Poulet au riz',                 'Ail',            2),
    ('Gratin dauphinois',             'Pomme de terre', 1000),
    ('Gratin dauphinois',             'Crème fraîche',  200),
    ('Gratin dauphinois',             'Lait',           300),
    ('Gratin dauphinois',             'Ail',            1),
    ('Gratin dauphinois',             'Fromage râpé',   100),
    ('Ratatouille',                   'Courgette',      2),
    ('Ratatouille',                   'Poivron',        2),
    ('Ratatouille',                   'Tomate',         4),
    ('Ratatouille',                   'Oignon',         1),
    ('Ratatouille',                   'Ail',            2),
    ('Salade de thon',                'Salade',         1),
    ('Salade de thon',                'Thon',           140),
    ('Salade de thon',                'Tomate',         2),
    ('Salade de thon',                'Œuf',            2),
    ('Crêpes',                        'Farine',         250),
    ('Crêpes',                        'Œuf',            3),
    ('Crêpes',                        'Lait',           500),
    ('Crêpes',                        'Beurre',         30),
    ('Quiche lorraine',               'Farine',         200),
    ('Quiche lorraine',               'Beurre',         100),
    ('Quiche lorraine',               'Œuf',            3),
    ('Quiche lorraine',               'Crème fraîche',  200),
    ('Quiche lorraine',               'Lardons',        200),
    ('Croque-monsieur',               'Pain de mie',    120),
    ('Croque-monsieur',               'Jambon',         80),
    ('Croque-monsieur',               'Fromage râpé',   60),
    ('Croque-monsieur',               'Beurre',         20),
    ('Pizza margherita',              'Farine',         250),
    ('Pizza margherita',              'Tomate',         3),
    ('Pizza margherita',              'Mozzarella',     125),
    ('Risotto aux champignons',       'Riz',            320),
    ('Risotto aux champignons',       'Champignons',    250),
    ('Risotto aux champignons',       'Oignon',         1),
    ('Risotto aux champignons',       'Beurre',         30),
    ('Risotto aux champignons',       'Fromage râpé',   50),
    ('Poêlée de courgettes au poulet', 'Poulet',        250),
    ('Poêlée de courgettes au poulet', 'Courgette',     2),
    ('Poêlée de courgettes au poulet', 'Ail',           1)
) AS v (recette, ingredient, quantite)
JOIN recette r ON r.source = 'DEMO' AND r.nom = v.recette
JOIN ingredient i ON i.nom = v.ingredient
WHERE NOT EXISTS (
    SELECT 1 FROM recette_ingredient ri WHERE ri.recette_id = r.id AND ri.ingredient_id = i.id
);
