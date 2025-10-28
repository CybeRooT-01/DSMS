-- Script de configuration pour la base de données ventes_stlouis
-- Connexion: mysql -h localhost -P 3600 -u root -pcyberoot

-- Création de la base de données si elle n'existe pas
CREATE DATABASE IF NOT EXISTS ventes_stlouis CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Utilisation de la base de données
USE ventes_stlouis;

-- Création de la table ventes
CREATE TABLE IF NOT EXISTS ventes (
    id CHAR(36) PRIMARY KEY COMMENT 'UUID de la vente',
    date_vente DATE NOT NULL COMMENT 'Date de la vente',
    montant DECIMAL(10,2) NOT NULL COMMENT 'Montant de la vente',
    produit VARCHAR(255) NOT NULL COMMENT 'Nom du produit vendu',
    region VARCHAR(50) NOT NULL COMMENT 'Région de la vente (STLOUIS)',
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Timestamp de dernière mise à jour',
    
    -- Index pour optimiser les requêtes de synchronisation
    INDEX idx_region (region),
    INDEX idx_updated_at (updated_at),
    INDEX idx_region_updated (region, updated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Table des ventes - Région Saint-Louis';

-- Création de l'utilisateur dsms_user si nécessaire
CREATE USER IF NOT EXISTS 'dsms_user'@'localhost' IDENTIFIED BY 'password';
GRANT ALL PRIVILEGES ON ventes_stlouis.* TO 'dsms_user'@'localhost';
FLUSH PRIVILEGES;
