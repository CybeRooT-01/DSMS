package com.example.dsms.service;

/**
 * Exception spécifique aux opérations de synchronisation
 * Utilisée pour encapsuler les erreurs liées à la synchronisation des données
 */
public class SyncException extends RuntimeException {
    
    private final String sourceRegion;
    private final String targetRegion;
    private final SyncErrorType errorType;
    
    public SyncException(String message) {
        super(message);
        this.sourceRegion = null;
        this.targetRegion = null;
        this.errorType = SyncErrorType.GENERAL;
    }
    
    public SyncException(String message, Throwable cause) {
        super(message, cause);
        this.sourceRegion = null;
        this.targetRegion = null;
        this.errorType = SyncErrorType.GENERAL;
    }
    
    public SyncException(String message, String sourceRegion, String targetRegion, SyncErrorType errorType) {
        super(message);
        this.sourceRegion = sourceRegion;
        this.targetRegion = targetRegion;
        this.errorType = errorType;
    }
    
    public SyncException(String message, Throwable cause, String sourceRegion, String targetRegion, SyncErrorType errorType) {
        super(message, cause);
        this.sourceRegion = sourceRegion;
        this.targetRegion = targetRegion;
        this.errorType = errorType;
    }
    
    public String getSourceRegion() {
        return sourceRegion;
    }
    
    public String getTargetRegion() {
        return targetRegion;
    }
    
    public SyncErrorType getErrorType() {
        return errorType;
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("SyncException{");
        sb.append("message='").append(getMessage()).append('\'');
        if (sourceRegion != null) {
            sb.append(", sourceRegion='").append(sourceRegion).append('\'');
        }
        if (targetRegion != null) {
            sb.append(", targetRegion='").append(targetRegion).append('\'');
        }
        sb.append(", errorType=").append(errorType);
        sb.append('}');
        return sb.toString();
    }
}