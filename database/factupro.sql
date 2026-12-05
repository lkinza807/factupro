-- =====================================================================
--  FactuPro - Script de création de la base MySQL + jeu de données de test
--  Usage :  mysql -u root -p < database/factupro.sql
--  (Les tables correspondent aux entités JPA Client, Facture, LigneFacture.)
-- =====================================================================
CREATE DATABASE IF NOT EXISTS factupro
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE factupro;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS lignes_facture;
DROP TABLE IF EXISTS factures;
DROP TABLE IF EXISTS clients;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------- clients
CREATE TABLE clients (
  id                BIGINT       NOT NULL AUTO_INCREMENT,
  nom               VARCHAR(100) NOT NULL,
  matricule_fiscal  VARCHAR(30)  NOT NULL,
  email             VARCHAR(120) NULL,
  adresse           VARCHAR(255) NULL,
  PRIMARY KEY (id),
  CONSTRAINT uq_client_matricule UNIQUE (matricule_fiscal)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------- factures
CREATE TABLE factures (
  id             BIGINT         NOT NULL AUTO_INCREMENT,
  numero         VARCHAR(20)    NOT NULL,
  statut         VARCHAR(15)    NOT NULL,
  date_emission  DATE           NOT NULL,
  date_echeance  DATE           NOT NULL,
  devise         VARCHAR(3)     NOT NULL DEFAULT 'TND',
  client_id      BIGINT         NOT NULL,
  total_ht       DECIMAL(15,3)  NOT NULL,
  total_tva      DECIMAL(15,3)  NOT NULL,
  timbre_fiscal  DECIMAL(15,3)  NOT NULL,
  total_ttc      DECIMAL(15,3)  NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uq_facture_numero UNIQUE (numero),
  CONSTRAINT fk_facture_client FOREIGN KEY (client_id) REFERENCES clients (id),
  CONSTRAINT ck_facture_statut CHECK (statut IN ('BROUILLON','EMISE','PAYEE','ANNULEE')),
  CONSTRAINT ck_facture_dates  CHECK (date_echeance >= date_emission)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------- lignes
CREATE TABLE lignes_facture (
  id                BIGINT         NOT NULL AUTO_INCREMENT,
  facture_id        BIGINT         NOT NULL,
  description       VARCHAR(255)   NOT NULL,
  quantite          DECIMAL(12,3)  NOT NULL,
  prix_unitaire_ht  DECIMAL(15,3)  NOT NULL,
  taux_tva          DECIMAL(5,2)   NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_ligne_facture FOREIGN KEY (facture_id) REFERENCES factures (id) ON DELETE CASCADE,
  CONSTRAINT ck_ligne_quantite CHECK (quantite > 0),
  CONSTRAINT ck_ligne_prix     CHECK (prix_unitaire_ht >= 0),
  CONSTRAINT ck_ligne_tva      CHECK (taux_tva IN (0, 7, 13, 19))
) ENGINE = InnoDB;

CREATE INDEX idx_facture_statut ON factures (statut);
CREATE INDEX idx_facture_client ON factures (client_id);

-- ---------------------------------------------------------------- jeu de test
-- (mêmes données que xml/facture.xml)
INSERT INTO clients (id, nom, matricule_fiscal, email, adresse) VALUES
  (1, 'Atelier Sfax Meuble', '1234567A', 'compta@sfaxmeuble.tn', 'Route de Tunis km 4, Sfax'),
  (2, 'Cabinet Ben Ali Conseil', '7654321B', 'contact@benali-conseil.tn', '12 Rue Habib Bourguiba, Sfax'),
  (3, 'Pharmacie Ennour', '2468135C', 'pharmacie.ennour@mail.tn', 'Avenue Hedi Chaker, Sfax'),
  (4, 'Medina Tech SARL', '1357924D/A/M/000', 'finance@medinatech.tn', 'Technopole de Sfax, Route de Gremda');

INSERT INTO factures (id, numero, statut, date_emission, date_echeance, devise, client_id,
                      total_ht, total_tva, timbre_fiscal, total_ttc) VALUES
  (1, 'FAC-2026-0001', 'PAYEE', '2026-01-15', '2026-02-14', 'TND', 1, 1740.000, 330.600, 1.000, 2071.600),
  (2, 'FAC-2026-0002', 'PAYEE', '2026-03-02', '2026-04-01', 'TND', 2, 1200.000, 228.000, 1.000, 1429.000),
  (3, 'FAC-2026-0003', 'EMISE', '2026-10-05', '2026-11-04', 'TND', 3, 825.000, 141.750, 1.000, 967.750),
  (4, 'FAC-2026-0004', 'EMISE', '2026-11-20', '2026-12-20', 'TND', 1, 722.000, 137.180, 1.000, 860.180),
  (5, 'FAC-2026-0005', 'BROUILLON', '2026-12-01', '2026-12-31', 'TND', 4, 510.000, 93.300, 1.000, 604.300),
  (6, 'FAC-2026-0006', 'ANNULEE', '2026-06-10', '2026-07-10', 'TND', 2, 1000.000, 190.000, 1.000, 1191.000);

INSERT INTO lignes_facture (facture_id, description, quantite, prix_unitaire_ht, taux_tva) VALUES
  (1, 'Développement site vitrine', 1, 1500.000, 19.00),
  (1, 'Hébergement annuel', 1, 240.000, 19.00),
  (2, 'Audit comptable mensuel', 3, 400.000, 19.00),
  (3, 'Formation Excel (journée)', 2, 350.000, 19.00),
  (3, 'Manuel de formation', 5, 25.000, 7.00),
  (4, 'Maintenance application', 4, 180.500, 19.00),
  (5, 'Consultation technique (jours)', 1.5, 300.000, 19.00),
  (5, 'Frais de déplacement', 1, 60.000, 13.00),
  (6, 'Mission de conseil (annulée)', 2, 500.000, 19.00);
