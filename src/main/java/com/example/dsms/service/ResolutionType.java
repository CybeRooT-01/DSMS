package com.example.dsms.service;

/**
 * Énumération représentant les différents types de résolution de conflits
 */
public enum ResolutionType {
    /**
     * La version source (plus récente) a gagné
     */
    SOURCE_WINS("Source gagne"),
    
    /**
     * La version cible (existante) a gagné
     */
    TARGET_WINS("Cible gagne"),
    
    /**
     * Erreur lors de la résolution du conflit
     */
    ERROR("Erreur"),
    
    /**
     * Pas de conflit détecté
     */
    NO_CONFLICT("Pas de conflit"),
    
    /**
     * Conflit résolu manuellement
     */
    MANUAL_RESOLUTION("Résolution manuelle");
    
    private final String description;
    
    ResolutionType(String description) {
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