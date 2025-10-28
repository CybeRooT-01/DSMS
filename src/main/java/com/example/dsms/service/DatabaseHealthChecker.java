package com.example.dsms.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Composant pour vérifier la santé et disponibilité des bases de données
 * Surveille l'état de connexion de chaque région
 */
@Component
public class DatabaseHealthChecker {
    
    private static final Logger logger = LoggerFactory.getLogger(DatabaseHealthChecker.class);
    
    private final DataSource dakarDataSource;
    private final DataSource thiesDataSource;
    private final DataSource stlDataSource;
    
    private final Map<String, LocalDateTime> lastHealthCheck = new HashMap<>();
    private final Map<String, Boolean> healthStatus = new HashMap<>();
    
    @Autowired
    public DatabaseHealthChecker(DataSource dakarDataSource, 
                               DataSource thiesDataSource, 
                               DataSource stlDataSource) {
        this.dakarDataSource = dakarDataSource;
        this.thiesDataSource = thiesDataSource;
        this.stlDataSource = stlDataSource;
        
        // Initialiser les statuts
        healthStatus.put("DAKAR", true);
        healthStatus.put("THIES", true);
        healthStatus.put("STLOUIS", true);
    }
    
    /**
     * Vérifie la santé de toutes les bases de données
     * @return map avec le statut de chaque région
     */
    public Map<String, Boolean> checkAllDatabases() {
        logger.debug("Vérification de la santé de toutes les bases de données");
        
        Map<String, Boolean> results = new HashMap<>();
        
        results.put("DAKAR", isDatabaseAvailable("DAKAR"));
        results.put("THIES", isDatabaseAvailable("THIES"));
        results.put("STLOUIS", isDatabaseAvailable("STLOUIS"));
        
        // Mettre à jour le cache des statuts
        healthStatus.putAll(results);
        
        long healthyCount = results.values().stream().mapToLong(healthy -> healthy ? 1 : 0).sum();
        logger.info("Vérification santé terminée: {}/{} bases de données disponibles", 
                   healthyCount, results.size());
        
        return results;
    }
    
    /**
     * Vérifie si une base de données spécifique est disponible
     * @param region nom de la région
     * @return true si la base est disponible
     */
    public boolean isDatabaseAvailable(String region) {
        logger.debug("Vérification de la disponibilité de la base {}", region);
        
        DataSource dataSource = getDataSourceForRegion(region);
        if (dataSource == null) {
            logger.error("DataSource non trouvé pour la région {}", region);
            return false;
        }
        
        try (Connection connection = dataSource.getConnection()) {
            // Test simple de connectivité
            boolean isValid = connection.isValid(5); // timeout de 5 secondes
            
            lastHealthCheck.put(region, LocalDateTime.now());
            healthStatus.put(region, isValid);
            
            if (isValid) {
                logger.debug("Base de données {} disponible", region);
            } else {
                logger.warn("Base de données {} non disponible (connexion invalide)", region);
            }
            
            return isValid;
            
        } catch (SQLException e) {
            logger.error("Erreur de connexion à la base {}: {}", region, e.getMessage());
            handleDatabaseFailure(region, e);
            return false;
        }
    }
    
    /**
     * Gère les échecs de connexion à une base de données
     * @param region région en échec
     * @param exception exception rencontrée
     */
    public void handleDatabaseFailure(String region, Exception exception) {
        logger.error("Échec de connexion à la base {}", region, exception);
        
        healthStatus.put(region, false);
        lastHealthCheck.put(region, LocalDateTime.now());
        
        // Enregistrer les métriques d'échec
        recordFailureMetrics(region, exception);
        
        // Notifier les autres composants si nécessaire
        notifyDatabaseFailure(region, exception);
    }
    
    /**
     * Récupère le DataSource pour une région donnée
     * @param region nom de la région
     * @return DataSource correspondant
     */
    private DataSource getDataSourceForRegion(String region) {
        switch (region.toUpperCase()) {
            case "DAKAR":
                return dakarDataSource;
            case "THIES":
                return thiesDataSource;
            case "STLOUIS":
                return stlDataSource;
            default:
                logger.error("Région non reconnue: {}", region);
                return null;
        }
    }
    
    /**
     * Enregistre les métriques d'échec pour monitoring
     * @param region région en échec
     * @param exception exception rencontrée
     */
    private void recordFailureMetrics(String region, Exception exception) {
        // Ici on pourrait intégrer avec des systèmes de métriques comme Micrometer
        logger.warn("METRIC: Database failure - Region: {}, Error: {}", region, exception.getMessage());
    }
    
    /**
     * Notifie les autres composants d'un échec de base de données
     * @param region région en échec
     * @param exception exception rencontrée
     */
    private void notifyDatabaseFailure(String region, Exception exception) {
        // Ici on pourrait envoyer des notifications, emails, etc.
        logger.error("ALERT: Database {} is unavailable - {}", region, exception.getMessage());
    }
    
    /**
     * Récupère le statut de santé actuel de toutes les régions
     * @return map des statuts de santé
     */
    public Map<String, Boolean> getCurrentHealthStatus() {
        return new HashMap<>(healthStatus);
    }
    
    /**
     * Récupère la date de dernière vérification pour une région
     * @param region nom de la région
     * @return timestamp de dernière vérification
     */
    public LocalDateTime getLastHealthCheck(String region) {
        return lastHealthCheck.get(region);
    }
    
    /**
     * Vérifie si au moins une base de données est disponible
     * @return true si au moins une base est disponible
     */
    public boolean isAnyDatabaseAvailable() {
        return healthStatus.values().stream().anyMatch(Boolean::booleanValue);
    }
    
    /**
     * Compte le nombre de bases de données disponibles
     * @return nombre de bases disponibles
     */
    public long getAvailableDatabaseCount() {
        return healthStatus.values().stream().mapToLong(healthy -> healthy ? 1 : 0).sum();
    }
    
    /**
     * Génère un rapport de santé détaillé
     * @return rapport de santé
     */
    public DatabaseHealthReport generateHealthReport() {
        DatabaseHealthReport report = new DatabaseHealthReport();
        report.setTimestamp(LocalDateTime.now());
        report.setHealthStatus(new HashMap<>(healthStatus));
        report.setLastChecks(new HashMap<>(lastHealthCheck));
        report.setTotalDatabases(healthStatus.size());
        report.setAvailableDatabases((int) getAvailableDatabaseCount());
        
        return report;
    }
}