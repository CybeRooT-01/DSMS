package com.example.dsms.service;

/**
 * Énumération représentant les différents statuts d'une synchronisation
 */
public enum SyncStatus {
    /**
     * Synchronisation en cours
     */
    IN_PROGRESS("En cours"),
    
    /**
     * Synchronisation terminée avec succès
     */
    SUCCESS("Succès"),
    
    /**
     * Synchronisation terminée avec des erreurs
     */
    COMPLETED_WITH_ERRORS("Terminé avec erreurs"),
    
    /**
     * Synchronisation échouée
     */
    FAILED("Échec"),
    
    /**
     * Synchronisation annulée
     */
    CANCELLED("Annulé");
    
    private final String description;
    
    SyncStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
    
    @Override
    public String toString() {
        return description;
    }
}