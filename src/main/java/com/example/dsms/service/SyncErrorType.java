package com.example.dsms.service;

/**
 * Énumération des types d'erreurs de synchronisation
 */
public enum SyncErrorType {
    /**
     * Erreur générale de synchronisation
     */
    GENERAL("Erreur générale"),
    
    /**
     * Erreur de connexion à la base de données
     */
    DATABASE_CONNECTION("Erreur de connexion"),
    
    /**
     * Erreur de résolution de conflit
     */
    CONFLICT_RESOLUTION("Erreur de résolution de conflit"),
    
    /**
     * Timeout de synchronisation
     */
    TIMEOUT("Timeout de synchronisation"),
    
    /**
     * Erreur de validation des données
     */
    DATA_VALIDATION("Erreur de validation des données"),
    
    /**
     * Erreur de transaction
     */
    TRANSACTION_ERROR("Erreur de transaction"),
    
    /**
     * Région non disponible
     */
    REGION_UNAVAILABLE("Région non disponible");
    
    private final String description;
    
    SyncErrorType(String description) {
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