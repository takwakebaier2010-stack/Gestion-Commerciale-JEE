/* =====================================================================
   Projet JEE - Application commerciale de gestion des ventes
   Script SQL Server : creation de la base, du login, des tables et des donnees de test
   A executer dans SSMS (ou Azure Data Studio) avec un compte administrateur.
   ===================================================================== */

USE master;
GO
IF DB_ID('GestionVentes') IS NULL
    CREATE DATABASE GestionVentes;
GO

/* Login SQL Server utilise par l'application (authentification SQL, pas besoin de DLL) */
IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = 'app_ventes')
    CREATE LOGIN app_ventes WITH PASSWORD = 'CHANGE_ME_SQL_PASSWORD', CHECK_POLICY = OFF;
GO

USE GestionVentes;
GO
IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = 'app_ventes')
    CREATE USER app_ventes FOR LOGIN app_ventes;
GO
ALTER ROLE db_owner ADD MEMBER app_ventes;
GO

/* ---------- Suppression des tables (ordre inverse des dependances) ---------- */
IF OBJECT_ID('historique')      IS NOT NULL DROP TABLE historique;
IF OBJECT_ID('reglement')       IS NOT NULL DROP TABLE reglement;
IF OBJECT_ID('ligne_facture')   IS NOT NULL DROP TABLE ligne_facture;
IF OBJECT_ID('facture')         IS NOT NULL DROP TABLE facture;
IF OBJECT_ID('ligne_bl')        IS NOT NULL DROP TABLE ligne_bl;
IF OBJECT_ID('bon_livraison')   IS NOT NULL DROP TABLE bon_livraison;
IF OBJECT_ID('ligne_commande')  IS NOT NULL DROP TABLE ligne_commande;
IF OBJECT_ID('commande')        IS NOT NULL DROP TABLE commande;
IF OBJECT_ID('produit')         IS NOT NULL DROP TABLE produit;
IF OBJECT_ID('client')          IS NOT NULL DROP TABLE client;
IF OBJECT_ID('utilisateur')     IS NOT NULL DROP TABLE utilisateur;
GO

/* ---------- Tables ---------- */
CREATE TABLE utilisateur (
    id_utilisateur INT IDENTITY(1,1) PRIMARY KEY,
    nom            NVARCHAR(50)  NOT NULL,
    prenom         NVARCHAR(50)  NOT NULL,
    email          NVARCHAR(100) NOT NULL UNIQUE,
    mot_de_passe   VARCHAR(64)   NOT NULL,            -- hash SHA-256 (hexadecimal)
    role           VARCHAR(100)  NOT NULL,            -- ex : COMMERCIAL ou COMMERCIAL,COMPTABLE (cumul possible)
    actif          BIT           NOT NULL DEFAULT 1
);

CREATE TABLE client (
    id_client          INT IDENTITY(1,1) PRIMARY KEY,
    raison_sociale     NVARCHAR(100) NOT NULL,
    adresse            NVARCHAR(200) NULL,
    telephone          VARCHAR(20)   NULL,
    email              NVARCHAR(100) NULL,
    identifiant_fiscal VARCHAR(30)   NULL,
    actif              BIT           NOT NULL DEFAULT 1
);

CREATE TABLE produit (
    id_produit     INT IDENTITY(1,1) PRIMARY KEY,
    reference      VARCHAR(30)   NOT NULL UNIQUE,
    designation    NVARCHAR(150) NOT NULL,
    prix_ht        DECIMAL(12,3) NOT NULL CHECK (prix_ht >= 0),
    taux_tva       DECIMAL(5,2)  NOT NULL CHECK (taux_tva >= 0 AND taux_tva <= 100),
    quantite_stock INT           NOT NULL DEFAULT 0 CHECK (quantite_stock >= 0),
    actif          BIT           NOT NULL DEFAULT 1
);

CREATE TABLE commande (
    id_commande    INT IDENTITY(1,1) PRIMARY KEY,
    numero         VARCHAR(30) NOT NULL UNIQUE,
    date_commande  DATE        NOT NULL,
    statut         VARCHAR(25) NOT NULL DEFAULT 'BROUILLON'
                   CHECK (statut IN ('BROUILLON','VALIDEE','PARTIELLEMENT_LIVREE','LIVREE','ANNULEE')),
    id_client      INT NOT NULL REFERENCES client(id_client),
    id_utilisateur INT NOT NULL REFERENCES utilisateur(id_utilisateur)
);

CREATE TABLE ligne_commande (
    id_ligne         INT IDENTITY(1,1) PRIMARY KEY,
    id_commande      INT NOT NULL REFERENCES commande(id_commande),
    id_produit       INT NOT NULL REFERENCES produit(id_produit),
    quantite         INT NOT NULL CHECK (quantite > 0),
    prix_unitaire_ht DECIMAL(12,3) NOT NULL CHECK (prix_unitaire_ht >= 0),  -- prix conserve dans la ligne
    taux_tva         DECIMAL(5,2)  NOT NULL,                                -- taux conserve dans la ligne
    CONSTRAINT uq_ligne_commande UNIQUE (id_commande, id_produit)
);

CREATE TABLE bon_livraison (
    id_bl       INT IDENTITY(1,1) PRIMARY KEY,
    numero      VARCHAR(30) NOT NULL UNIQUE,
    date_bl     DATE        NOT NULL,
    statut      VARCHAR(10) NOT NULL DEFAULT 'EMIS' CHECK (statut IN ('EMIS','ANNULE')),
    id_commande INT NOT NULL REFERENCES commande(id_commande)
);

CREATE TABLE ligne_bl (
    id_ligne_bl       INT IDENTITY(1,1) PRIMARY KEY,
    id_bl             INT NOT NULL REFERENCES bon_livraison(id_bl),
    id_ligne_commande INT NOT NULL REFERENCES ligne_commande(id_ligne),
    quantite_livree   INT NOT NULL CHECK (quantite_livree > 0),
    CONSTRAINT uq_ligne_bl UNIQUE (id_bl, id_ligne_commande)
);

CREATE TABLE facture (
    id_facture   INT IDENTITY(1,1) PRIMARY KEY,
    numero       VARCHAR(30)   NOT NULL UNIQUE,
    date_facture DATE          NOT NULL,
    montant_ht   DECIMAL(12,3) NOT NULL DEFAULT 0,
    montant_tva  DECIMAL(12,3) NOT NULL DEFAULT 0,
    montant_ttc  DECIMAL(12,3) NOT NULL DEFAULT 0,
    statut       VARCHAR(25)   NOT NULL DEFAULT 'NON_REGLEE'
                 CHECK (statut IN ('NON_REGLEE','PARTIELLEMENT_REGLEE','REGLEE','ANNULEE')),
    id_commande  INT NOT NULL REFERENCES commande(id_commande)
);

CREATE TABLE ligne_facture (
    id_ligne_facture  INT IDENTITY(1,1) PRIMARY KEY,
    id_facture        INT NOT NULL REFERENCES facture(id_facture),
    id_ligne_bl       INT NOT NULL REFERENCES ligne_bl(id_ligne_bl),
    quantite_facturee INT NOT NULL CHECK (quantite_facturee > 0),
    prix_unitaire_ht  DECIMAL(12,3) NOT NULL,
    taux_tva          DECIMAL(5,2)  NOT NULL
);

CREATE TABLE reglement (
    id_reglement    INT IDENTITY(1,1) PRIMARY KEY,
    date_reglement  DATE          NOT NULL,
    montant         DECIMAL(12,3) NOT NULL CHECK (montant > 0),
    mode_reglement  VARCHAR(20)   NOT NULL CHECK (mode_reglement IN ('ESPECES','VIREMENT','CHEQUE','AUTRE')),
    reference       VARCHAR(50)   NULL,
    id_facture      INT NOT NULL REFERENCES facture(id_facture)
);

CREATE TABLE historique (
    id_historique  INT IDENTITY(1,1) PRIMARY KEY,
    date_operation DATETIME2     NOT NULL DEFAULT SYSDATETIME(),
    id_utilisateur INT           NULL REFERENCES utilisateur(id_utilisateur),
    action         VARCHAR(50)   NOT NULL,
    details        NVARCHAR(300) NULL
);
GO

/* ---------- Donnees de test ---------- */
/* Mots de passe : hash SHA-256 en hexadecimal minuscule (meme calcul que dans le code Java) */
INSERT INTO utilisateur (nom, prenom, email, mot_de_passe, role) VALUES
(N'Ben Ali',  N'Admin',  'admin@ventes.tn',       LOWER(CONVERT(VARCHAR(64), HASHBYTES('SHA2_256','CHANGE_ME_ADMIN_PASSWORD'), 2)),      'ADMIN'),
(N'Trabelsi', N'Salma',  'commercial@ventes.tn',  LOWER(CONVERT(VARCHAR(64), HASHBYTES('SHA2_256','CHANGE_ME_COMMERCIAL_PASSWORD'), 2)), 'COMMERCIAL'),
(N'Gharbi',   N'Karim',  'magasinier@ventes.tn',  LOWER(CONVERT(VARCHAR(64), HASHBYTES('SHA2_256','CHANGE_ME_STOCK_PASSWORD'), 2)),    'MAGASINIER'),
(N'Mansouri', N'Ines',   'comptable@ventes.tn',   LOWER(CONVERT(VARCHAR(64), HASHBYTES('SHA2_256','CHANGE_ME_ACCOUNTING_PASSWORD'), 2)),     'COMPTABLE'),
(N'Demo',     N'Compte', 'demo@ventes.tn',        LOWER(CONVERT(VARCHAR(64), HASHBYTES('SHA2_256','CHANGE_ME_DEMO_PASSWORD'), 2)),       'COMMERCIAL,MAGASINIER,COMPTABLE');

INSERT INTO client (raison_sociale, adresse, telephone, email, identifiant_fiscal) VALUES
(N'Société Nour Informatique', N'12 rue de la Liberté, Tunis',  '71 123 456', 'contact@nour-info.tn',  '1234567/A/M/000'),
(N'Librairie El Manar',        N'5 avenue Habib Bourguiba, Sousse', '73 987 654', 'elmanar@exemple.tn', '7654321/B/N/000'),
(N'Ahmed Ben Salah',           N'Cité Ennasr, Ariana',          '98 111 222', 'ahmed.bensalah@exemple.tn', NULL);

INSERT INTO produit (reference, designation, prix_ht, taux_tva, quantite_stock) VALUES
('CLV-001', N'Clavier sans fil',           45.000, 19, 40),
('SOU-001', N'Souris ergonomique',         28.500, 19, 60),
('ECR-024', N'Écran 24 pouces',           389.000, 19, 15),
('CAS-010', N'Casque audio',               79.900, 19, 25),
('PAP-A4',  N'Ramette papier A4',          12.500,  7, 200),
('STY-050', N'Boîte de 50 stylos',          8.200,  7, 80);
GO

SELECT 'Base GestionVentes prete.' AS message;
