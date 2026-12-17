
-- =====================================================
-- DJASSAFLY
-- Fichier : test_data.sql
-- Description : Donnees de test de la base de donnees
-- A executer apres schema.sql sur une base vide
-- =====================================================

BEGIN;

-- 1. UTILISATEURS
INSERT INTO utilisateur
(id_utilisateur, nom, prenom, email, telephone, mot_de_passe, role)
VALUES
(1, 'ADMIN', 'DjassaFly', 'admin@example.com',
 '0595220925', 'admin2026', 'ADMIN'),

(2, 'CLIENT', 'Laurent', 'laurent@example.com',
 '0707102177', 'client444', 'CLIENT'),

(3, 'CLIENT', 'Christelle', 'christelle@example.com',
 '0161232326', 'client444', 'CLIENT'),

(4, 'EXPRESS', 'Transitaire', 'transitaire@example.com',
 '0758853783', 'transitaire2026', 'TRANSITAIRE');


-- 2. CLIENTS
INSERT INTO client
(id_client, id_utilisateur, adresse, ville, pays)
VALUES
(1, 2, NULL, NULL, 'Côte d''Ivoire'),
(2, 3, NULL, NULL, 'Côte d''Ivoire');


-- 3. TRANSITAIRE
INSERT INTO transitaire
(id_transitaire, id_utilisateur, nom_entreprise,
 adresse_entrepot, ville_entrepot)
VALUES
(1, 4, 'Express CI', 'Entrepôt principal', 'Abidjan');


-- 4. COMMANDE
INSERT INTO commande
(id_commande, id_client, date_commande, montant_articles,
 frais_service, frais_livraison, montant_total, statut_commande)
VALUES
(1, 1, '2026-12-13 18:13:37',
 25000, 2000, 5000, 32000, 'EN_ATTENTE');


-- 5. ARTICLES
INSERT INTO article
(id_article, id_commande, lien_produit, nom_produit,
 taille, couleur, quantite, prix_unitaire, image_produit)
VALUES
(1, 1, 'https://fr.shein.com/', 'Haut femme',
 'M', 'Blanc', 1, 10000, NULL),

(2, 1, 'https://fr.shein.com/', 'Pantalon femme',
 'M', 'Noir', 1, 15000, NULL);


-- 6. PAIEMENT
INSERT INTO paiement
(id_paiement, id_commande, date_paiement, montant_paye,
 mode_paiement, statut_paiement, reference_transaction)
VALUES
(1, 1, '2026-12-13 18:21:38',
 32000, 'ORANGE_MONEY', 'REUSSI', 'TEST-DJF-001');


-- 7. LIVRAISON
INSERT INTO livraison
(id_livraison, id_commande, id_transitaire, numero_suivi,
 date_expedition, date_prevue, date_reelle,
 statut_livraison, adresse_destination)
VALUES
(1, 1, 1, 'DJF-TEST-001',
 NULL, '2027-01-15', NULL,
 'EN_ATTENTE', 'Grand-Bassam, Côte d''Ivoire');


-- 8. NOTIFICATION
INSERT INTO notification
(id_notification, id_client, objet, message,
 type_notification, statut_envoi, date_envoi)
VALUES
(1, 1, 'Confirmation de commande',
 'Votre commande DJF-TEST-001 a été enregistrée.',
 'COMMANDE', 'ENVOYEE', '2026-12-13 18:24:25');


-- 9. HISTORIQUE DES STATUTS
INSERT INTO historique_statut
(id_historique, id_commande, ancien_statut,
 nouveau_statut, date_modification, commentaire)
VALUES
(1, 1, NULL, 'EN_ATTENTE',
 '2026-12-13 18:25:01', 'Création de la commande de test');


-- 10. REINITIALISATION DES SEQUENCES
SELECT setval(pg_get_serial_sequence('utilisateur', 'id_utilisateur'),
              (SELECT MAX(id_utilisateur) FROM utilisateur));

SELECT setval(pg_get_serial_sequence('client', 'id_client'),
              (SELECT MAX(id_client) FROM client));

SELECT setval(pg_get_serial_sequence('transitaire', 'id_transitaire'),
              (SELECT MAX(id_transitaire) FROM transitaire));

SELECT setval(pg_get_serial_sequence('commande', 'id_commande'),
              (SELECT MAX(id_commande) FROM commande));

SELECT setval(pg_get_serial_sequence('article', 'id_article'),
              (SELECT MAX(id_article) FROM article));

SELECT setval(pg_get_serial_sequence('paiement', 'id_paiement'),
              (SELECT MAX(id_paiement) FROM paiement));

SELECT setval(pg_get_serial_sequence('livraison', 'id_livraison'),
              (SELECT MAX(id_livraison) FROM livraison));

SELECT setval(pg_get_serial_sequence('notification', 'id_notification'),
              (SELECT MAX(id_notification) FROM notification));

SELECT setval(pg_get_serial_sequence('historique_statut', 'id_historique'),
              (SELECT MAX(id_historique) FROM historique_statut));

COMMIT;
