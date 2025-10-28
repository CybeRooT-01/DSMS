package com.example.dsms.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Classe représentant le résultat d'une opération de synchronisation
 * Contient les statistiques et détails de la synchronisation
 */
public class SyncResult {
    
    private int recordsSynced;
    private int conflictsResolved;
    private int errorsEncountered;
    private LocalDateTime syncTimestamp;
    private Map<String, String> regionStatus;
    private List<String> errorMessages;
    private SyncStatus status;
    
    public SyncResult() {
        this.syncTimestamp = LocalDateTime.now();
        this.regionStatus = new HashMap<>();
        this.errorMessages = new ArrayList<>();
        this.status = SyncStatus.IN_PROGRESS;
    }
    
    public SyncResult(int recordsSynced, int conflictsResolved, int errorsEncountered) {
        this();
        this.recordsSynced = recordsSynced;
        this.conflictsResolved = conflictsResolved;
        this.errorsEncountered = errorsEncountered;
        this.status = errorsEncountered > 0 ? SyncStatus.COMPLETED_WITH_ERRORS : SyncStatus.SUCCESS;
    }
    
    // Getters et Setters
    public int getRecordsSynced() {
        return recordsSynced;
    }
    
    public void setRecordsSynced(int recordsSynced) {
        this.recordsSynced = recordsSynced;
    }
    
    public int getConflictsResolved() {
        return conflictsResolved;
    }
    
    public void setConflictsResolved(int conflictsResolved) {
        this.conflictsResolved = conflictsResolved;
    }
    
    public int getErrorsEncountered() {
        return errorsEncountered;
    }
    
    public void setErrorsEncountered(int errorsEncountered) {
        this.errorsEncountered = errorsEncountered;
    }
    
    public LocalDateTime getSyncTimestamp() {
        return syncTimestamp;
    }
    
    public void setSyncTimestamp(LocalDateTime syncTimestamp) {
        this.syncTimestamp = syncTimestamp;
    }
    
    public Map<String, String> getRegionStatus() {
        return regionStatus;
    }
    
    public void setRegionStatus(Map<String, String> regionStatus) {
        this.regionStatus = regionStatus;
    }
    
    public List<String> getErrorMessages() {
        return errorMessages;
    }
    
    public void setErrorMessages(List<String> errorMessages) {
        this.errorMessages = errorMessages;
    }
    
    public SyncStatus getStatus() {
        return status;
    }
    
    public void setStatus(SyncStatus status) {
        this.status = status;
    }
    
    // Méthodes utilitaires
    public void addError(String errorMessage) {
        this.errorMessages.add(errorMessage);
        this.errorsEncountered++;
    }
    
    public void setRegionStatus(String region, String status) {
        this.regionStatus.put(region, status);
    }
    
    public void incrementRecordsSynced() {
        this.recordsSynced++;
    }
    
    public void incrementConflictsResolved() {
        this.conflictsResolved++;
    }
    
    public boolean hasErrors() {
        return errorsEncountered > 0;
    }
    
    public boolean isSuccessful() {
        return status == SyncStatus.SUCCESS;
    }
    
    @Override
    public String toString() {
        return "SyncResult{" +
                "recordsSynced=" + recordsSynced +
                ", conflictsResolved=" + conflictsResolved +
                ", errorsEncountered=" + errorsEncountered +
                ", syncTimestamp=" + syncTimestamp +
                ", status=" + status +
                ", regionStatus=" + regionStatus +
                ", errorMessages=" + errorMessages +
                '}';
    }
}