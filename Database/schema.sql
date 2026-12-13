
CREATE TABLE utilisateur (
    id_utilisateur SERIAL PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    telephone VARCHAR(20),
    mot_de_passe VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL
        CHECK (role IN ('CLIENT', 'ADMIN', 'TRANSITAIRE')),
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE client (
    id_client SERIAL PRIMARY KEY,
    id_utilisateur INTEGER UNIQUE NOT NULL
        REFERENCES utilisateur(id_utilisateur),
    adresse TEXT,
    ville VARCHAR(100),
    pays VARCHAR(100) DEFAULT 'Côte d''Ivoire'
);

CREATE TABLE transitaire (
    id_transitaire SERIAL PRIMARY KEY,
    id_utilisateur INTEGER UNIQUE NOT NULL
        REFERENCES utilisateur(id_utilisateur),
    nom_entreprise VARCHAR(150) NOT NULL,
    adresse_entrepot TEXT,
    ville_entrepot VARCHAR(100)
);

CREATE TABLE commande (
    id_commande SERIAL PRIMARY KEY,
    id_client INTEGER NOT NULL REFERENCES client(id_client),
    date_commande TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    montant_articles NUMERIC(12,2) NOT NULL,
    frais_service NUMERIC(12,2) DEFAULT 0,
    frais_livraison NUMERIC(12,2) DEFAULT 0,
    montant_total NUMERIC(12,2) NOT NULL,
    statut_commande VARCHAR(30) DEFAULT 'EN_ATTENTE'
);

CREATE TABLE article (
    id_article SERIAL PRIMARY KEY,
    id_commande INTEGER NOT NULL REFERENCES commande(id_commande),
    lien_produit TEXT NOT NULL,
    nom_produit VARCHAR(200),
    taille VARCHAR(50),
    couleur VARCHAR(50),
    quantite INTEGER NOT NULL CHECK (quantite > 0),
    prix_unitaire NUMERIC(12,2) NOT NULL,
    image_produit TEXT
);

CREATE TABLE paiement (
    id_paiement SERIAL PRIMARY KEY,
    id_commande INTEGER NOT NULL REFERENCES commande(id_commande),
    date_paiement TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    montant_paye NUMERIC(12,2) NOT NULL,
    mode_paiement VARCHAR(30),
    statut_paiement VARCHAR(30) DEFAULT 'EN_ATTENTE',
    reference_transaction VARCHAR(150)
);

CREATE TABLE livraison (
    id_livraison SERIAL PRIMARY KEY,
    id_commande INTEGER NOT NULL REFERENCES commande(id_commande),
    id_transitaire INTEGER REFERENCES transitaire(id_transitaire),
    numero_suivi VARCHAR(100),
    date_expedition DATE,
    date_prevue DATE,
    date_reelle DATE,
    statut_livraison VARCHAR(30) DEFAULT 'EN_ATTENTE',
    adresse_destination TEXT NOT NULL
);

CREATE TABLE notification (
    id_notification SERIAL PRIMARY KEY,
    id_client INTEGER NOT NULL REFERENCES client(id_client),
    objet VARCHAR(150),
    message TEXT NOT NULL,
    type_notification VARCHAR(50),
    statut_envoi VARCHAR(30) DEFAULT 'EN_ATTENTE',
    date_envoi TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE historique_statut (
    id_historique SERIAL PRIMARY KEY,
    id_commande INTEGER NOT NULL REFERENCES commande(id_commande),
    ancien_statut VARCHAR(30),
    nouveau_statut VARCHAR(30) NOT NULL,
    date_modification TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    commentaire TEXT
);
