-- A executer dans la base gestion_achat, apres 02_tables.sql.

-- ---------- Données de départ ----------

INSERT INTO parametre (cle, valeur) VALUES
    ('tolerance_prix_pct',             '3'),
    ('tolerance_delai_paiement_j',     '15'),
    ('tolerance_facture_prix_pct',     '2'),
    ('tolerance_facture_quantite',     '0'),
    ('nb_min_fournisseurs',            '3'),
    ('taux_tva_defaut',                '20');

INSERT INTO seuil_approbation (montant_min, role) VALUES
    (0,      'CHEF_COMPTABLE'),
    (100000, 'DIRECTEUR_SERVICE');

