-- F4 : photo du plat, lue dans le champ « image » du JSON-LD de la page de la recette importée.
-- On garde l'adresse de l'image sur le site d'origine : l'image n'est ni copiée ni modifiée.
-- NULL : pas de photo (recette de démonstration, ou page sans image exploitable).
ALTER TABLE recette ADD COLUMN photo_url VARCHAR(500);
