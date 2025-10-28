package com.example.dsms.service;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Classe représentant la résolution d'un conflit lors de la synchronisation
 * Trace les détails de la résolution pour audit et debugging
 */
public class ConflictResolution {
    
    private UUID recordId;
    private String sourceRegion;
    private String targetRegion;
    private LocalDateTime sourceTimestamp;
    private LocalDateTime targetTimestamp;
    private ResolutionType resolution;
    private LocalDateTime resolutionTimestamp;
    private String details;
    
    public ConflictResolution() {
        this.resolutionTimestamp = LocalDateTime.now();
    }
    
    public ConflictResolution(UUID recordId, String sourceRegion, String targetRegion,
                            LocalDateTime sourceTimestamp, LocalDateTime targetTimestamp,
                            ResolutionType resolution) {
        this();
        this.recordId = recordId;
        this.sourceRegion = sourceRegion;
        this.targetRegion = targetRegion;
        this.sourceTimestamp = sourceTimestamp;
        this.targetTimestamp = targetTimestamp;
        this.resolution = resolution;
    }
    
    // Getters et Setters
    public UUID getRecordId() {
        return recordId;
    }
    
    public void setRecordId(UUID recordId) {
        this.recordId = recordId;
    }
    
    public String getSourceRegion() {
        return sourceRegion;
    }
    
    public void setSourceRegion(String sourceRegion) {
        this.sourceRegion = sourceRegion;
    }
    
    public String getTargetRegion() {
        return targetRegion;
    }
    
    public void setTargetRegion(String targetRegion) {
        this.targetRegion = targetRegion;
    }
    
    public LocalDateTime getSourceTimestamp() {
        return sourceTimestamp;
    }
    
    public void setSourceTimestamp(LocalDateTime sourceTimestamp) {
        this.sourceTimestamp = sourceTimestamp;
    }
    
    public LocalDateTime getTargetTimestamp() {
        return targetTimestamp;
    }
    
    public void setTargetTimestamp(LocalDateTime targetTimestamp) {
        this.targetTimestamp = targetTimestamp;
    }
    
    public ResolutionType getResolution() {
        return resolution;
    }
    
    public void setResolution(ResolutionType resolution) {
        this.resolution = resolution;
    }
    
    public LocalDateTime getResolutionTimestamp() {
        return resolutionTimestamp;
    }
    
    public void setResolutionTimestamp(LocalDateTime resolutionTimestamp) {
        this.resolutionTimestamp = resolutionTimestamp;
    }
    
    public String getDetails() {
        return details;
    }
    
    public void setDetails(String details) {
        this.details = details;
    }
    
    // Méthodes utilitaires
    public boolean wasSourceWinner() {
        return resolution == ResolutionType.SOURCE_WINS;
    }
    
    public boolean wasTargetWinner() {
        return resolution == ResolutionType.TARGET_WINS;
    }
    
    public boolean hadError() {
        return resolution == ResolutionType.ERROR;
    }
    
    @Override
    public String toString() {
        return "ConflictResolution{" +
                "recordId=" + recordId +
                ", sourceRegion='" + sourceRegion + '\'' +
                ", targetRegion='" + targetRegion + '\'' +
                ", sourceTimestamp=" + sourceTimestamp +
                ", targetTimestamp=" + targetTimestamp +
                ", resolution=" + resolution +
                ", resolutionTimestamp=" + resolutionTimestamp +
                ", details='" + details + '\'' +
                '}';
    }
}