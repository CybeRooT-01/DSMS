package com.example.dsms.service;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Rapport de santé des bases de données
 * Contient les informations de statut et métriques de disponibilité
 */
public class DatabaseHealthReport {
    
    private LocalDateTime timestamp;
    private Map<String, Boolean> healthStatus;
    private Map<String, LocalDateTime> lastChecks;
    private int totalDatabases;
    private int availableDatabases;
    
    public DatabaseHealthReport() {
        this.timestamp = LocalDateTime.now();
    }
    
    // Getters et Setters
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public Map<String, Boolean> getHealthStatus() {
        return healthStatus;
    }
    
    public void setHealthStatus(Map<String, Boolean> healthStatus) {
        this.healthStatus = healthStatus;
    }
    
    public Map<String, LocalDateTime> getLastChecks() {
        return lastChecks;
    }
    
    public void setLastChecks(Map<String, LocalDateTime> lastChecks) {
        this.lastChecks = lastChecks;
    }
    
    public int getTotalDatabases() {
        return totalDatabases;
    }
    
    public void setTotalDatabases(int totalDatabases) {
        this.totalDatabases = totalDatabases;
    }
    
    public int getAvailableDatabases() {
        return availableDatabases;
    }
    
    public void setAvailableDatabases(int availableDatabases) {
        this.availableDatabases = availableDatabases;
    }
    
    // Méthodes utilitaires
    public boolean isAllDatabasesHealthy() {
        return availableDatabases == totalDatabases;
    }
    
    public boolean isAnyDatabaseHealthy() {
        return availableDatabases > 0;
    }
    
    public double getHealthPercentage() {
        if (totalDatabases == 0) return 0.0;
        return (double) availableDatabases / totalDatabases * 100.0;
    }
    
    @Override
    public String toString() {
        return "DatabaseHealthReport{" +
                "timestamp=" + timestamp +
                ", totalDatabases=" + totalDatabases +
                ", availableDatabases=" + availableDatabases +
                ", healthPercentage=" + String.format("%.1f", getHealthPercentage()) + "%" +
                ", healthStatus=" + healthStatus +
                '}';
    }
}