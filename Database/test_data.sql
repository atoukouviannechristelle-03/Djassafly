-- ==========================================
-- 4. NOUVELLES COMMANDES
-- ==========================================

-- Commande 2 : Christelle
INSERT INTO commande (
    id_client,
    montant_articles,
    frais_service,
    frais_livraison,
    montant_total,
    statut_commande
)
VALUES (
    2,
    35000,
    3000,
    7000,
    45000,
    'PAYEE'
);

-- Commande 3 : Laurent
INSERT INTO commande (
    id_client,
    montant_articles,
    frais_service,
    frais_livraison,
    montant_total,
    statut_commande
)
VALUES (
    1,
    48000,
    4000,
    8000,
    60000,
    'EXPEDIE'
);

-- ==========================================
-- 5. ARTICLES DES NOUVELLES COMMANDES
-- ==========================================

-- Articles de la commande 2 (Christelle)
INSERT INTO article (
    id_commande,
    lien_produit,
    nom_produit,
    taille,
    couleur,
    quantite,
    prix_unitaire
)
VALUES
(2, 'https://shein.com/produit1', 'Robe femme', 'M', 'Rouge', 1, 20000),
(2, 'https://shein.com/produit2', 'Sac femme', 'Unique', 'Noir', 1, 15000);

-- Articles de la commande 3 (Laurent)
INSERT INTO article (
    id_commande,
    lien_produit,
    nom_produit,
    taille,
    couleur,
    quantite,
    prix_unitaire
)
VALUES
(3, 'https://shein.com/produit3', 'Chaussures femme', '39', 'Blanc', 1, 30000),
(3, 'https://shein.com/produit4', 'Ensemble femme', 'M', 'Bleu', 1, 18000);

-- ==========================================
-- 6. PAIEMENTS DES NOUVELLES COMMANDES
-- ==========================================

-- Paiement de Christelle
INSERT INTO paiement (
    id_commande,
    montant_paye,
    mode_paiement,
    statut_paiement,
    reference_transaction
)
VALUES (
    2,
    45000,
    'ORANGE_MONEY',
    'REUSSI',
    'TEST-DJF-002'
);

-- Paiement de Laurent
INSERT INTO paiement (
    id_commande,
    montant_paye,
    mode_paiement,
    statut_paiement,
    reference_transaction
)
VALUES (
    3,
    60000,
    'MTN_MOBILE_MONEY',
    'REUSSI',
    'TEST-DJF-003'
);

-- ==========================================
-- 7. LIVRAISONS DES NOUVELLES COMMANDES
-- ==========================================

-- Livraison de Christelle
INSERT INTO livraison (
    id_commande,
    id_transitaire,
    numero_suivi,
    date_prevue,
    statut_livraison,
    adresse_destination
)
VALUES (
    2,
    1,
    'DJF-TEST-002',
    '2027-01-20',
    'EN_ATTENTE',
    'Abidjan, Côte d''Ivoire'
);

-- Livraison de Laurent
INSERT INTO livraison (
    id_commande,
    id_transitaire,
    numero_suivi,
    date_prevue,
    statut_livraison,
    adresse_destination
)
VALUES (
    3,
    1,
    'DJF-TEST-003',
    '2027-01-25',
    'EN_COURS',
    'Grand-Bassam, Côte d''Ivoire'
);

-- ==========================================
-- 8. NOTIFICATIONS DES NOUVELLES COMMANDES
-- ==========================================

-- Notification de Christelle
INSERT INTO notification (
    id_client,
    objet,
    message,
    type_notification,
    statut_envoi
)
VALUES (
    2,
    'Confirmation de commande',
    'Bonjour Christelle, votre commande a été enregistrée avec succès.',
    'COMMANDE',
    'ENVOYEE'
);

-- Notification de Laurent
INSERT INTO notification (
    id_client,
    objet,
    message,
    type_notification,
    statut_envoi
)
VALUES (
    1,
    'Mise à jour de commande',
    'Bonjour Laurent, votre commande est en cours de traitement.',
    'COMMANDE',
    'ENVOYEE'
);