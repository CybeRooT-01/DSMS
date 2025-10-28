-- Migration V1: Création de la table ventes pour la base ventes_stlouis
-- Flyway migration for Saint-Louis database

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
