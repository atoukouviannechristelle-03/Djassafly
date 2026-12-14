
-- =========================================================
-- DJASSAFLY
-- Schema de la base de donnees PostgreSQL
-- Base : djassafly
-- 9 tables
--
-- IMPORTANT :
-- Ce script cree une nouvelle base vide.
-- Ne pas l'executer directement sur une base existante.
-- =========================================================


-- =========================================================
-- 1. UTILISATEUR
-- =========================================================

CREATE TABLE utilisateur (
    id_utilisateur SERIAL PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    telephone VARCHAR(20),
    mot_de_passe VARCHAR(255) NOT NULL,

    role VARCHAR(20) NOT NULL
        CONSTRAINT utilisateur_role_check
        CHECK (role IN ('CLIENT', 'ADMIN', 'TRANSITAIRE')),

    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


-- =========================================================
-- 2. CLIENT
-- =========================================================

CREATE TABLE client (
    id_client SERIAL PRIMARY KEY,

    id_utilisateur INTEGER UNIQUE NOT NULL
        REFERENCES utilisateur(id_utilisateur),

    adresse TEXT,
    ville VARCHAR(100),
    pays VARCHAR(100) DEFAULT 'Côte d''Ivoire'
);


-- =========================================================
-- 3. TRANSITAIRE
-- =========================================================

CREATE TABLE transitaire (
    id_transitaire SERIAL PRIMARY KEY,

    id_utilisateur INTEGER UNIQUE NOT NULL
        REFERENCES utilisateur(id_utilisateur),

    nom_entreprise VARCHAR(150) NOT NULL,
    adresse_entrepot TEXT,
    ville_entrepot VARCHAR(100)
);


-- =========================================================
-- 4. COMMANDE
-- =========================================================

CREATE TABLE commande (
    id_commande SERIAL PRIMARY KEY,

    id_client INTEGER NOT NULL
        REFERENCES client(id_client),

    date_commande TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    montant_articles NUMERIC(12,2) NOT NULL,
    frais_service NUMERIC(12,2) DEFAULT 0,
    frais_livraison NUMERIC(12,2) DEFAULT 0,
    montant_total NUMERIC(12,2) NOT NULL,

    statut_commande VARCHAR(30) DEFAULT 'EN_ATTENTE',

    CONSTRAINT chk_commande_montants
        CHECK (
            montant_articles >= 0
            AND frais_service >= 0
            AND frais_livraison >= 0
            AND montant_total >= 0
        )
);


-- =========================================================
-- 5. ARTICLE
-- =========================================================

CREATE TABLE article (
    id_article SERIAL PRIMARY KEY,

    id_commande INTEGER NOT NULL
        REFERENCES commande(id_commande),

    lien_produit TEXT NOT NULL,
    nom_produit VARCHAR(200),
    taille VARCHAR(50),
    couleur VARCHAR(50),

    quantite INTEGER NOT NULL
        CONSTRAINT article_quantite_check
        CHECK (quantite > 0),

    prix_unitaire NUMERIC(12,2) NOT NULL
        CONSTRAINT chk_article_prix
        CHECK (prix_unitaire >= 0),

    image_produit TEXT
);


-- =========================================================
-- 6. PAIEMENT
-- =========================================================

CREATE TABLE paiement (
    id_paiement SERIAL PRIMARY KEY,

    id_commande INTEGER NOT NULL
        REFERENCES commande(id_commande),

    date_paiement TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    montant_paye NUMERIC(12,2) NOT NULL
        CONSTRAINT chk_paiement_montant
        CHECK (montant_paye >= 0),

    mode_paiement VARCHAR(30) NOT NULL
        CONSTRAINT chk_mode_paiement
        CHECK (
            mode_paiement IN (
                'ORANGE_MONEY',
                'MTN_MOBILE_MONEY',
                'WAVE'
            )
        ),

    statut_paiement VARCHAR(30) DEFAULT 'EN_ATTENTE'
        CONSTRAINT chk_statut_paiement
        CHECK (
            statut_paiement IN (
                'EN_ATTENTE',
                'REUSSI',
                'ECHOUE'
            )
        ),

    reference_transaction VARCHAR(150)
);


-- =========================================================
-- 7. LIVRAISON
-- =========================================================

CREATE TABLE livraison (
    id_livraison SERIAL PRIMARY KEY,

    id_commande INTEGER NOT NULL
        REFERENCES commande(id_commande),

    id_transitaire INTEGER
        REFERENCES transitaire(id_transitaire),

    numero_suivi VARCHAR(100),
    date_expedition DATE,
    date_prevue DATE,
    date_reelle DATE,

    statut_livraison VARCHAR(30) DEFAULT 'EN_ATTENTE',

    adresse_destination TEXT NOT NULL
);


-- =========================================================
-- 8. NOTIFICATION
-- =========================================================

CREATE TABLE notification (
    id_notification SERIAL PRIMARY KEY,

    id_client INTEGER NOT NULL
        REFERENCES client(id_client),

    objet VARCHAR(150),
    message TEXT NOT NULL,
    type_notification VARCHAR(50),

    statut_envoi VARCHAR(30) DEFAULT 'EN_ATTENTE',
    date_envoi TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


-- =========================================================
-- 9. HISTORIQUE DES STATUTS
-- =========================================================

CREATE TABLE historique_statut (
    id_historique SERIAL PRIMARY KEY,

    id_commande INTEGER NOT NULL
        REFERENCES commande(id_commande),

    ancien_statut VARCHAR(30),
    nouveau_statut VARCHAR(30) NOT NULL,

    date_modification TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    commentaire TEXT
);


-- =========================================================
-- FIN DU SCHEMA DJASSAFLY
-- =========================================================
