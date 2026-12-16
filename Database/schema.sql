
-- =========================================================
-- DJASSAFLY - SCHEMA POSTGRESQL
-- Base de données : djassafly
-- 9 tables avec leurs relations et contraintes
-- À exécuter une seule fois dans une base vide
-- =========================================================


-- 1. TABLE UTILISATEUR
CREATE TABLE utilisateur (
    id_utilisateur SERIAL PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    telephone VARCHAR(20) NOT NULL UNIQUE,
    mot_de_passe VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,

    CONSTRAINT utilisateur_role_check
        CHECK (role IN ('CLIENT', 'ADMIN', 'TRANSITAIRE')),

    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


-- 2. TABLE CLIENT
CREATE TABLE client (
    id_client SERIAL PRIMARY KEY,
    id_utilisateur INTEGER NOT NULL UNIQUE,
    adresse TEXT,
    ville VARCHAR(100),
    pays VARCHAR(100) DEFAULT 'Côte d''Ivoire',

    CONSTRAINT client_id_utilisateur_fkey
        FOREIGN KEY (id_utilisateur)
        REFERENCES utilisateur(id_utilisateur)
);


-- 3. TABLE TRANSITAIRE
CREATE TABLE transitaire (
    id_transitaire SERIAL PRIMARY KEY,
    id_utilisateur INTEGER NOT NULL UNIQUE,
    nom_entreprise VARCHAR(150) NOT NULL,
    adresse_entrepot TEXT,
    ville_entrepot VARCHAR(100),

    CONSTRAINT transitaire_id_utilisateur_fkey
        FOREIGN KEY (id_utilisateur)
        REFERENCES utilisateur(id_utilisateur)
);


-- 4. TABLE COMMANDE
CREATE TABLE commande (
    id_commande SERIAL PRIMARY KEY,
    id_client INTEGER NOT NULL,
    date_commande TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    montant_articles NUMERIC(12,2) NOT NULL,
    frais_service NUMERIC(12,2) DEFAULT 0,
    frais_livraison NUMERIC(12,2) DEFAULT 0,
    montant_total NUMERIC(12,2) NOT NULL,
   statut_commande VARCHAR(30) DEFAULT 'PANIER',

    CONSTRAINT commande_id_client_fkey
        FOREIGN KEY (id_client)
        REFERENCES client(id_client),

    CONSTRAINT chk_commande_montants
        CHECK (
            montant_articles >= 0
            AND frais_service >= 0
            AND frais_livraison >= 0
            AND montant_total >= 0
            AND montant_total = montant_articles + frais_service + frais_livraison
        )
);


-- 5. TABLE ARTICLE
CREATE TABLE article (
    id_article SERIAL PRIMARY KEY,
    id_commande INTEGER NOT NULL,
    lien_produit TEXT NOT NULL,
    nom_produit VARCHAR(200),
    taille VARCHAR(50),
    couleur VARCHAR(50),
    quantite INTEGER NOT NULL,
    prix_unitaire NUMERIC(12,2) NOT NULL,
    image_produit TEXT,

    CONSTRAINT article_id_commande_fkey
        FOREIGN KEY (id_commande)
        REFERENCES commande(id_commande),

    CONSTRAINT article_quantite_check
        CHECK (quantite > 0),

    CONSTRAINT chk_article_prix
        CHECK (prix_unitaire >= 0)
);


-- 6. TABLE PAIEMENT
CREATE TABLE paiement (
    id_paiement SERIAL PRIMARY KEY,
    id_commande INTEGER NOT NULL,
    date_paiement TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    montant_paye NUMERIC(12,2) NOT NULL,
    mode_paiement VARCHAR(30),
    statut_paiement VARCHAR(30) DEFAULT 'EN_ATTENTE',
    reference_transaction VARCHAR(150),

    CONSTRAINT paiement_id_commande_fkey
        FOREIGN KEY (id_commande)
        REFERENCES commande(id_commande),

    CONSTRAINT chk_paiement_montant
        CHECK (montant_paye >= 0),

    CONSTRAINT chk_mode_paiement
        CHECK (
            mode_paiement IN (
                'ORANGE_MONEY',
                'MTN_MOBILE_MONEY',
                'WAVE',
                'Carte_visa'
            )
        ),

    CONSTRAINT chk_statut_paiement
        CHECK (
            statut_paiement IN (
                'EN_ATTENTE',
                'REUSSI',
                'ECHOUE'
            )
        )
);


-- 7. TABLE LIVRAISON
CREATE TABLE livraison (
    id_livraison SERIAL PRIMARY KEY,
    id_commande INTEGER NOT NULL,
    id_transitaire INTEGER,
    numero_suivi VARCHAR(100),
    date_expedition DATE,
    date_prevue DATE,
    date_reelle DATE,
    statut_livraison VARCHAR(30) DEFAULT 'EN_ATTENTE',
    adresse_destination TEXT NOT NULL,

    CONSTRAINT livraison_id_commande_fkey
        FOREIGN KEY (id_commande)
        REFERENCES commande(id_commande),

    CONSTRAINT livraison_id_transitaire_fkey
        FOREIGN KEY (id_transitaire)
        REFERENCES transitaire(id_transitaire)
);


-- 8. TABLE NOTIFICATION
CREATE TABLE notification (
    id_notification SERIAL PRIMARY KEY,
    id_client INTEGER NOT NULL,
    objet VARCHAR(150),
    message TEXT NOT NULL,
    type_notification VARCHAR(50),
    statut_envoi VARCHAR(30) DEFAULT 'EN_ATTENTE',
    date_envoi TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT notification_id_client_fkey
        FOREIGN KEY (id_client)
        REFERENCES client(id_client)
);


-- 9. TABLE HISTORIQUE_STATUT
CREATE TABLE historique_statut (
    id_historique SERIAL PRIMARY KEY,
    id_commande INTEGER NOT NULL,
    ancien_statut VARCHAR(30),
    nouveau_statut VARCHAR(30) NOT NULL,
    date_modification TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    commentaire TEXT,

    CONSTRAINT historique_statut_id_commande_fkey
        FOREIGN KEY (id_commande)
        REFERENCES commande(id_commande)
);


-- =========================================================
-- FIN DU SCHEMA DJASSAFLY
-- =========================================================
