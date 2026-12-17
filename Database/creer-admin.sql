-- Création du compte administrateur DjassaFly

INSERT INTO utilisateur (
    nom,
    prenom,
    email,
    telephone,
    mot_de_passe,
    role
)
VALUES (
    'Admin',
    'DjassaFly',
    'admin@djassafly.ci',
    '0101010101',
    '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9',
    'ADMIN'
);