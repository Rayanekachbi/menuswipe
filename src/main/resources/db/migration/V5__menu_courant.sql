-- F2 : le menu n'est plus lié à une semaine. Chaque utilisateur a un seul menu, remplacé à chaque validation,
-- qui garde le nombre de personnes choisi au moment de la validation.

ALTER TABLE menu DROP CONSTRAINT uk_menu_utilisateur_semaine;
ALTER TABLE menu DROP COLUMN semaine_du;
ALTER TABLE menu ADD CONSTRAINT uk_menu_utilisateur UNIQUE (utilisateur_id);

-- valeurs par défaut uniquement pour les éventuelles lignes existantes, retirées ensuite :
-- l'application renseigne toujours ces colonnes
ALTER TABLE menu ADD COLUMN nb_personnes INTEGER NOT NULL DEFAULT 1;
ALTER TABLE menu ALTER COLUMN nb_personnes DROP DEFAULT;
ALTER TABLE menu ADD CONSTRAINT ck_menu_nb_personnes CHECK (nb_personnes >= 1);

ALTER TABLE menu ADD COLUMN cree_le TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE menu ALTER COLUMN cree_le DROP DEFAULT;
