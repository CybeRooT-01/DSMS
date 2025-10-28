package com.example.dsms.service;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Rapport de métriques de synchronisation
 * Contient toutes les statistiques de performance et d'utilisation
 */
public class SyncMetricsReport {
    
    private int totalSyncOperations;
    private int successfulSyncs;
    private int failedSyncs;
    private int conflictsResolved;
    private long totalRecordsSynced;
    private double averageSyncTimeMs;
    private double successRate;
    private double averageRecordsPerSync;
    private Duration longestSyncDuration;
    private Duration shortestSyncDuration;
    private LocalDateTime firstSyncTime;
    private LocalDateTime lastSyncTime;
    private LocalDateTime reportTimestamp;
    
    // Getters et Setters
    public int getTotalSyncOperations() {
        return totalSyncOperations;
    }
    
    public void setTotalSyncOperations(int totalSyncOperations) {
        this.totalSyncOperations = totalSyncOperations;
    }
    
    public int getSuccessfulSyncs() {
        return successfulSyncs;
    }
    
    public void setSuccessfulSyncs(int successfulSyncs) {
        this.successfulSyncs = successfulSyncs;
    }
    
    public int getFailedSyncs() {
        return failedSyncs;
    }
    
    public void setFailedSyncs(int failedSyncs) {
        this.failedSyncs = failedSyncs;
    }
    
    public int getConflictsResolved() {
        return conflictsResolved;
    }
    
    public void setConflictsResolved(int conflictsResolved) {
        this.conflictsResolved = conflictsResolved;
    }
    
    public long getTotalRecordsSynced() {
        return totalRecordsSynced;
    }
    
    public void setTotalRecordsSynced(long totalRecordsSynced) {
        this.totalRecordsSynced = totalRecordsSynced;
    }
    
    public double getAverageSyncTimeMs() {
        return averageSyncTimeMs;
    }
    
    public void setAverageSyncTimeMs(double averageSyncTimeMs) {
        this.averageSyncTimeMs = averageSyncTimeMs;
    }
    
    public double getSuccessRate() {
        return successRate;
    }
    
    public void setSuccessRate(double successRate) {
        this.successRate = successRate;
    }
    
    public double getAverageRecordsPerSync() {
        return averageRecordsPerSync;
    }
    
    public void setAverageRecordsPerSync(double averageRecordsPerSync) {
        this.averageRecordsPerSync = averageRecordsPerSync;
    }
    
    public Duration getLongestSyncDuration() {
        return longestSyncDuration;
    }
    
    public void setLongestSyncDuration(Duration longestSyncDuration) {
        this.longestSyncDuration = longestSyncDuration;
    }
    
    public Duration getShortestSyncDuration() {
        return shortestSyncDuration;
    }
    
    public void setShortestSyncDuration(Duration shortestSyncDuration) {
        this.shortestSyncDuration = shortestSyncDuration;
    }
    
    public LocalDateTime getFirstSyncTime() {
        return firstSyncTime;
    }
    
    public void setFirstSyncTime(LocalDateTime firstSyncTime) {
        this.firstSyncTime = firstSyncTime;
    }
    
    public LocalDateTime getLastSyncTime() {
        return lastSyncTime;
    }
    
    public void setLastSyncTime(LocalDateTime lastSyncTime) {
        this.lastSyncTime = lastSyncTime;
    }
    
    public LocalDateTime getReportTimestamp() {
        return reportTimestamp;
    }
    
    public void setReportTimestamp(LocalDateTime reportTimestamp) {
        this.reportTimestamp = reportTimestamp;
    }
    
    @Override
    public String toString() {
        return "SyncMetricsReport{" +
                "totalSyncOperations=" + totalSyncOperations +
                ", successfulSyncs=" + successfulSyncs +
                ", failedSyncs=" + failedSyncs +
                ", conflictsResolved=" + conflictsResolved +
                ", totalRecordsSynced=" + totalRecordsSynced +
                ", averageSyncTimeMs=" + String.format("%.2f", averageSyncTimeMs) +
                ", successRate=" + String.format("%.1f", successRate) + "%" +
                ", averageRecordsPerSync=" + String.format("%.1f", averageRecordsPerSync) +
                ", longestSyncDuration=" + longestSyncDuration +
                ", shortestSyncDuration=" + shortestSyncDuration +
                ", firstSyncTime=" + firstSyncTime +
                ", lastSyncTime=" + lastSyncTime +
                ", reportTimestamp=" + reportTimestamp +
                '}';
    }
}