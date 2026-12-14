-- F3 : références environnementales, indépendantes du menu.
-- NULL signifie « information inconnue ».
CREATE TABLE comparaison_reference (
    ingredient_id BIGINT PRIMARY KEY REFERENCES ingredient (id),
    facteur_kg_co2e_par_kg NUMERIC(24, 12),
    grammes_par_ml NUMERIC(24, 12),
    grammes_par_piece NUMERIC(24, 12),
    statut_saison VARCHAR(20) NOT NULL,
    source_carbone TEXT NOT NULL DEFAULT '',
    source_conversion TEXT NOT NULL DEFAULT '',
    source_saison TEXT NOT NULL DEFAULT '',

    CONSTRAINT ck_comparaison_facteur CHECK (
        facteur_kg_co2e_par_kg >= 0
    ),
    CONSTRAINT ck_comparaison_ml CHECK (
        grammes_par_ml > 0
    ),
    CONSTRAINT ck_comparaison_piece CHECK (
        grammes_par_piece > 0
    ),
    CONSTRAINT ck_comparaison_statut CHECK (
        statut_saison IN ('DOCUMENTE', 'NON_APPLICABLE', 'INCONNU')
    ),
    CONSTRAINT ck_comparaison_source_carbone CHECK (
        facteur_kg_co2e_par_kg IS NULL
        OR LENGTH(TRIM(source_carbone)) > 0
    ),
    CONSTRAINT ck_comparaison_source_conversion CHECK (
        (grammes_par_ml IS NULL AND grammes_par_piece IS NULL)
        OR LENGTH(TRIM(source_conversion)) > 0
    ),
    CONSTRAINT ck_comparaison_source_saison CHECK (
        statut_saison <> 'DOCUMENTE'
        OR LENGTH(TRIM(source_saison)) > 0
    )
);

-- Une ligne par mois de saison : 1 = janvier, 12 = décembre.
CREATE TABLE comparaison_mois_saison (
    ingredient_id BIGINT NOT NULL
        REFERENCES comparaison_reference (ingredient_id)
        ON DELETE CASCADE,
    mois INTEGER NOT NULL,

    PRIMARY KEY (ingredient_id, mois),
    CONSTRAINT ck_comparaison_mois CHECK (
        mois BETWEEN 1 AND 12
    )
);