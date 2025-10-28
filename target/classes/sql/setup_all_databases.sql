-- Script de configuration pour toutes les bases de données
-- Connexion: mysql -h localhost -P 3600 -u root -pcyberoot
-- Exécution: mysql -h localhost -P 3600 -u root -pcyberoot < setup_all_databases.sql

-- ============================================
-- Configuration de la base ventes_dakar
-- ============================================
CREATE DATABASE IF NOT EXISTS ventes_dakar CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ventes_dakar;

CREATE TABLE IF NOT EXISTS ventes (
    id CHAR(36) PRIMARY KEY COMMENT 'UUID de la vente',
    date_vente DATE NOT NULL COMMENT 'Date de la vente',
    montant DECIMAL(10,2) NOT NULL COMMENT 'Montant de la vente',
    produit VARCHAR(255) NOT NULL COMMENT 'Nom du produit vendu',
    region VARCHAR(50) NOT NULL COMMENT 'Région de la vente',
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Timestamp de dernière mise à jour',
    INDEX idx_region (region),
    INDEX idx_updated_at (updated_at),
    INDEX idx_region_updated (region, updated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Table des ventes - Région Dakar';

-- ============================================
-- Configuration de la base ventes_thies
-- ============================================
CREATE DATABASE IF NOT EXISTS ventes_thies CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ventes_thies;

CREATE TABLE IF NOT EXISTS ventes (
    id CHAR(36) PRIMARY KEY COMMENT 'UUID de la vente',
    date_vente DATE NOT NULL COMMENT 'Date de la vente',
    montant DECIMAL(10,2) NOT NULL COMMENT 'Montant de la vente',
    produit VARCHAR(255) NOT NULL COMMENT 'Nom du produit vendu',
    region VARCHAR(50) NOT NULL COMMENT 'Région de la vente',
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Timestamp de dernière mise à jour',
    INDEX idx_region (region),
    INDEX idx_updated_at (updated_at),
    INDEX idx_region_updated (region, updated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Table des ventes - Région Thiès';

-- ============================================
-- Configuration de la base ventes_stlouis
-- ============================================
CREATE DATABASE IF NOT EXISTS ventes_stlouis CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ventes_stlouis;

CREATE TABLE IF NOT EXISTS ventes (
    id CHAR(36) PRIMARY KEY COMMENT 'UUID de la vente',
    date_vente DATE NOT NULL COMMENT 'Date de la vente',
    montant DECIMAL(10,2) NOT NULL COMMENT 'Montant de la vente',
    produit VARCHAR(255) NOT NULL COMMENT 'Nom du produit vendu',
    region VARCHAR(50) NOT NULL COMMENT 'Région de la vente',
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Timestamp de dernière mise à jour',
    INDEX idx_region (region),
    INDEX idx_updated_at (updated_at),
    INDEX idx_region_updated (region, updated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Table des ventes - Région Saint-Louis';

-- ============================================
-- Création de l'utilisateur dsms_user
-- ============================================
CREATE USER IF NOT EXISTS 'dsms_user'@'localhost' IDENTIFIED BY 'password';
GRANT ALL PRIVILEGES ON ventes_dakar.* TO 'dsms_user'@'localhost';
GRANT ALL PRIVILEGES ON ventes_thies.* TO 'dsms_user'@'localhost';
GRANT ALL PRIVILEGES ON ventes_stlouis.* TO 'dsms_user'@'localhost';
FLUSH PRIVILEGES;

SELECT 'Toutes les bases de données ont été créées avec succès!' AS Status;
