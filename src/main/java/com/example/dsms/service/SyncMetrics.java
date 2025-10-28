package com.example.dsms.service;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Composant pour collecter et gérer les métriques de performance de synchronisation
 */
@Component
public class SyncMetrics {
    
    private final AtomicInteger totalSyncOperations = new AtomicInteger(0);
    private final AtomicInteger successfulSyncs = new AtomicInteger(0);
    private final AtomicInteger failedSyncs = new AtomicInteger(0);
    private final AtomicInteger conflictsResolved = new AtomicInteger(0);
    private final AtomicLong totalRecordsSynced = new AtomicLong(0);
    private final AtomicLong totalSyncTimeMs = new AtomicLong(0);
    
    private LocalDateTime lastSyncTime;
    private LocalDateTime firstSyncTime;
    private Duration longestSyncDuration = Duration.ZERO;
    private Duration shortestSyncDuration = Duration.ofDays(1); // Valeur initiale élevée
    
    /**
     * Enregistre le début d'une opération de synchronisation
     * @return timestamp de début
     */
    public LocalDateTime recordSyncStart() {
        LocalDateTime startTime = LocalDateTime.now();
        totalSyncOperations.incrementAndGet();
        
        if (firstSyncTime == null) {
            firstSyncTime = startTime;
        }
        
        return startTime;
    }
    
    /**
     * Enregistre la fin d'une opération de synchronisation
     * @param startTime timestamp de début
     * @param result résultat de la synchronisation
     */
    public void recordSyncEnd(LocalDateTime startTime, SyncResult result) {
        LocalDateTime endTime = LocalDateTime.now();
        Duration syncDuration = Duration.between(startTime, endTime);
        
        lastSyncTime = endTime;
        totalSyncTimeMs.addAndGet(syncDuration.toMillis());
        
        // Mettre à jour les durées min/max
        if (syncDuration.compareTo(longestSyncDuration) > 0) {
            longestSyncDuration = syncDuration;
        }
        if (syncDuration.compareTo(shortestSyncDuration) < 0) {
            shortestSyncDuration = syncDuration;
        }
        
        // Mettre à jour les compteurs basés sur le résultat
        if (result.isSuccessful()) {
            successfulSyncs.incrementAndGet();
        } else {
            failedSyncs.incrementAndGet();
        }
        
        conflictsResolved.addAndGet(result.getConflictsResolved());
        totalRecordsSynced.addAndGet(result.getRecordsSynced());
    }
    
    /**
     * Calcule la durée moyenne de synchronisation
     * @return durée moyenne en millisecondes
     */
    public double getAverageSyncTimeMs() {
        int operations = totalSyncOperations.get();
        if (operations == 0) return 0.0;
        return (double) totalSyncTimeMs.get() / operations;
    }
    
    /**
     * Calcule le taux de succès des synchronisations
     * @return taux de succès en pourcentage
     */
    public double getSuccessRate() {
        int total = totalSyncOperations.get();
        if (total == 0) return 0.0;
        return (double) successfulSyncs.get() / total * 100.0;
    }
    
    /**
     * Calcule le nombre moyen d'enregistrements synchronisés par opération
     * @return moyenne d'enregistrements par sync
     */
    public double getAverageRecordsPerSync() {
        int operations = successfulSyncs.get();
        if (operations == 0) return 0.0;
        return (double) totalRecordsSynced.get() / operations;
    }
    
    /**
     * Génère un rapport de métriques complet
     * @return rapport de métriques
     */
    public SyncMetricsReport generateReport() {
        SyncMetricsReport report = new SyncMetricsReport();
        
        report.setTotalSyncOperations(totalSyncOperations.get());
        report.setSuccessfulSyncs(successfulSyncs.get());
        report.setFailedSyncs(failedSyncs.get());
        report.setConflictsResolved(conflictsResolved.get());
        report.setTotalRecordsSynced(totalRecordsSynced.get());
        report.setAverageSyncTimeMs(getAverageSyncTimeMs());
        report.setSuccessRate(getSuccessRate());
        report.setAverageRecordsPerSync(getAverageRecordsPerSync());
        report.setLongestSyncDuration(longestSyncDuration);
        report.setShortestSyncDuration(shortestSyncDuration.equals(Duration.ofDays(1)) ? Duration.ZERO : shortestSyncDuration);
        report.setFirstSyncTime(firstSyncTime);
        report.setLastSyncTime(lastSyncTime);
        report.setReportTimestamp(LocalDateTime.now());
        
        return report;
    }
    
    /**
     * Remet à zéro toutes les métriques
     */
    public void reset() {
        totalSyncOperations.set(0);
        successfulSyncs.set(0);
        failedSyncs.set(0);
        conflictsResolved.set(0);
        totalRecordsSynced.set(0);
        totalSyncTimeMs.set(0);
        lastSyncTime = null;
        firstSyncTime = null;
        longestSyncDuration = Duration.ZERO;
        shortestSyncDuration = Duration.ofDays(1);
    }
    
    // Getters pour accès direct aux métriques
    public int getTotalSyncOperations() {
        return totalSyncOperations.get();
    }
    
    public int getSuccessfulSyncs() {
        return successfulSyncs.get();
    }
    
    public int getFailedSyncs() {
        return failedSyncs.get();
    }
    
    public int getConflictsResolved() {
        return conflictsResolved.get();
    }
    
    public long getTotalRecordsSynced() {
        return totalRecordsSynced.get();
    }
    
    public LocalDateTime getLastSyncTime() {
        return lastSyncTime;
    }
    
    public LocalDateTime getFirstSyncTime() {
        return firstSyncTime;
    }
    
    public Duration getLongestSyncDuration() {
        return longestSyncDuration;
    }
    
    public Duration getShortestSyncDuration() {
        return shortestSyncDuration.equals(Duration.ofDays(1)) ? Duration.ZERO : shortestSyncDuration;
    }
}