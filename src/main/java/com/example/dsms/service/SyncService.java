package com.example.dsms.service;

import com.example.dsms.entity.Vente;
import com.example.dsms.repository.VenteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Service de synchronisation automatique entre les bases de données régionales
 * Implémente la stratégie Last-Write-Wins pour la résolution de conflits
 */
@Service
public class SyncService {
    
    private static final Logger logger = LoggerFactory.getLogger(SyncService.class);
    
    private final MultiVenteService multiVenteService;
    private final DatabaseHealthChecker healthChecker;
    private final SyncMetrics syncMetrics;
    
    @Value("${sync.enabled:true}")
    private boolean syncEnabled;
    
    private final List<ConflictResolution> conflictHistory = new ArrayList<>();
    
    @Autowired
    public SyncService(MultiVenteService multiVenteService, 
                      DatabaseHealthChecker healthChecker,
                      SyncMetrics syncMetrics) {
        this.multiVenteService = multiVenteService;
        this.healthChecker = healthChecker;
        this.syncMetrics = syncMetrics;
    }
    
    /**
     * Synchronisation automatique programmée
     * Exécutée selon l'intervalle configuré dans application.yml
     */
    @Scheduled(fixedDelayString = "${sync.interval:30000}")
    public void synchronizeAll() {
        if (!syncEnabled) {
            logger.debug("Synchronisation désactivée, passage ignoré");
            return;
        }
        
        logger.info("Début de la synchronisation automatique");
        LocalDateTime startTime = syncMetrics.recordSyncStart();
        
        try {
            // Vérifier la santé des bases avant synchronisation
            Map<String, Boolean> healthStatus = healthChecker.checkAllDatabases();
            long availableDatabases = healthStatus.values().stream().mapToLong(healthy -> healthy ? 1 : 0).sum();
            
            if (availableDatabases < 2) {
                logger.warn("Synchronisation annulée: seulement {} base(s) disponible(s)", availableDatabases);
                SyncResult errorResult = new SyncResult();
                errorResult.setStatus(SyncStatus.CANCELLED);
                errorResult.addError("Pas assez de bases de données disponibles pour la synchronisation");
                syncMetrics.recordSyncEnd(startTime, errorResult);
                return;
            }
            
            SyncResult result = performFullSync();
            syncMetrics.recordSyncEnd(startTime, result);
            logSyncActivity("Synchronisation automatique terminée", result.toString());
            
            if (result.hasErrors()) {
                logger.warn("Synchronisation terminée avec {} erreurs", result.getErrorsEncountered());
            } else {
                logger.info("Synchronisation réussie: {} enregistrements synchronisés, {} conflits résolus", 
                           result.getRecordsSynced(), result.getConflictsResolved());
            }
            
        } catch (Exception e) {
            logger.error("Erreur lors de la synchronisation automatique", e);
            SyncResult errorResult = new SyncResult();
            errorResult.setStatus(SyncStatus.FAILED);
            errorResult.addError("Erreur lors de la synchronisation: " + e.getMessage());
            syncMetrics.recordSyncEnd(startTime, errorResult);
        }
    }
    
    /**
     * Synchronisation manuelle déclenchée par l'utilisateur
     * @return résultat de la synchronisation
     */
    public SyncResult manualSync() {
        logger.info("Début de la synchronisation manuelle");
        LocalDateTime startTime = syncMetrics.recordSyncStart();
        
        try {
            // Vérifier la santé des bases avant synchronisation
            Map<String, Boolean> healthStatus = healthChecker.checkAllDatabases();
            long availableDatabases = healthStatus.values().stream().mapToLong(healthy -> healthy ? 1 : 0).sum();
            
            if (availableDatabases < 2) {
                logger.warn("Synchronisation manuelle annulée: seulement {} base(s) disponible(s)", availableDatabases);
                SyncResult errorResult = new SyncResult();
                errorResult.setStatus(SyncStatus.CANCELLED);
                errorResult.addError("Pas assez de bases de données disponibles pour la synchronisation");
                syncMetrics.recordSyncEnd(startTime, errorResult);
                return errorResult;
            }
            
            SyncResult result = performFullSync();
            syncMetrics.recordSyncEnd(startTime, result);
            logSyncActivity("Synchronisation manuelle terminée", result.toString());
            
            logger.info("Synchronisation manuelle terminée: {} enregistrements synchronisés, {} conflits résolus", 
                       result.getRecordsSynced(), result.getConflictsResolved());
            
            return result;
            
        } catch (Exception e) {
            logger.error("Erreur lors de la synchronisation manuelle", e);
            SyncResult errorResult = new SyncResult();
            errorResult.setStatus(SyncStatus.FAILED);
            errorResult.addError("Erreur lors de la synchronisation: " + e.getMessage());
            syncMetrics.recordSyncEnd(startTime, errorResult);
            return errorResult;
        }
    }
    
    /**
     * Effectue une synchronisation complète entre toutes les régions
     * @return résultat de la synchronisation
     */
    private SyncResult performFullSync() {
        SyncResult result = new SyncResult();
        List<String> regions = multiVenteService.getSupportedRegions();
        
        // Marquer toutes les régions comme disponibles au début
        for (String region : regions) {
            result.setRegionStatus(region, "AVAILABLE");
        }
        
        // Synchroniser chaque paire de régions
        for (int i = 0; i < regions.size(); i++) {
            for (int j = i + 1; j < regions.size(); j++) {
                String sourceRegion = regions.get(i);
                String targetRegion = regions.get(j);
                
                try {
                    // Synchroniser dans les deux sens
                    SyncResult partialResult1 = syncBetweenRegions(sourceRegion, targetRegion);
                    SyncResult partialResult2 = syncBetweenRegions(targetRegion, sourceRegion);
                    
                    // Agréger les résultats
                    result.setRecordsSynced(result.getRecordsSynced() + 
                                          partialResult1.getRecordsSynced() + 
                                          partialResult2.getRecordsSynced());
                    result.setConflictsResolved(result.getConflictsResolved() + 
                                              partialResult1.getConflictsResolved() + 
                                              partialResult2.getConflictsResolved());
                    result.getErrorMessages().addAll(partialResult1.getErrorMessages());
                    result.getErrorMessages().addAll(partialResult2.getErrorMessages());
                    
                } catch (Exception e) {
                    logger.error("Erreur lors de la synchronisation entre {} et {}", sourceRegion, targetRegion, e);
                    result.addError("Erreur sync " + sourceRegion + "-" + targetRegion + ": " + e.getMessage());
                    result.setRegionStatus(sourceRegion, "ERROR");
                    result.setRegionStatus(targetRegion, "ERROR");
                }
            }
        }
        
        // Déterminer le statut final
        if (result.getErrorsEncountered() == 0) {
            result.setStatus(SyncStatus.SUCCESS);
        } else if (result.getRecordsSynced() > 0) {
            result.setStatus(SyncStatus.COMPLETED_WITH_ERRORS);
        } else {
            result.setStatus(SyncStatus.FAILED);
        }
        
        return result;
    }
    
    /**
     * Synchronise les données entre deux régions spécifiques
     * @param sourceRegion région source
     * @param targetRegion région cible
     * @return résultat de la synchronisation
     */
    public SyncResult syncBetweenRegions(String sourceRegion, String targetRegion) {
        logger.debug("Synchronisation de {} vers {}", sourceRegion, targetRegion);
        
        SyncResult result = new SyncResult();
        
        try {
            VenteRepository sourceRepo = getRepositoryForRegion(sourceRegion);
            VenteRepository targetRepo = getRepositoryForRegion(targetRegion);
            
            List<Vente> sourceVentes = sourceRepo.findAll();
            
            for (Vente sourceVente : sourceVentes) {
                Optional<Vente> targetVenteOpt = targetRepo.findById(sourceVente.getId());
                
                if (targetVenteOpt.isPresent()) {
                    // Conflit potentiel - comparer les timestamps
                    Vente targetVente = targetVenteOpt.get();
                    
                    if (isConflict(sourceVente, targetVente)) {
                        Vente resolvedVente = resolveConflict(sourceVente, targetVente);
                        
                        if (resolvedVente.equals(sourceVente)) {
                            // Source gagne - mettre à jour la cible
                            targetRepo.save(sourceVente);
                            result.incrementConflictsResolved();
                            
                            ConflictResolution resolution = new ConflictResolution(
                                sourceVente.getId(), sourceRegion, targetRegion,
                                sourceVente.getUpdatedAt(), targetVente.getUpdatedAt(),
                                ResolutionType.SOURCE_WINS
                            );
                            conflictHistory.add(resolution);
                            
                            logger.debug("Conflit résolu pour {}: source {} gagne sur cible {}", 
                                        sourceVente.getId(), sourceRegion, targetRegion);
                        }
                    }
                } else {
                    // Enregistrement manquant dans la cible - l'ajouter
                    targetRepo.save(sourceVente);
                    result.incrementRecordsSynced();
                    
                    logger.debug("Enregistrement {} ajouté à {}", sourceVente.getId(), targetRegion);
                }
            }
            
        } catch (Exception e) {
            logger.error("Erreur lors de la synchronisation {} -> {}", sourceRegion, targetRegion, e);
            result.addError("Erreur sync " + sourceRegion + " -> " + targetRegion + ": " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * Détermine s'il y a un conflit entre deux versions d'un enregistrement
     * @param source version source
     * @param target version cible
     * @return true s'il y a conflit
     */
    private boolean isConflict(Vente source, Vente target) {
        // Conflit si les timestamps sont différents et que les données diffèrent
        if (source.getUpdatedAt().equals(target.getUpdatedAt())) {
            return false; // Même timestamp, pas de conflit
        }
        
        // Vérifier si les données importantes diffèrent
        return !Objects.equals(source.getDateVente(), target.getDateVente()) ||
               !Objects.equals(source.getMontant(), target.getMontant()) ||
               !Objects.equals(source.getProduit(), target.getProduit());
    }
    
    /**
     * Résout un conflit en utilisant la stratégie Last-Write-Wins
     * @param source version source
     * @param target version cible
     * @return version gagnante
     */
    private Vente resolveConflict(Vente source, Vente target) {
        logger.debug("Résolution de conflit pour l'enregistrement {}: source={}, target={}", 
                    source.getId(), source.getUpdatedAt(), target.getUpdatedAt());
        
        // Stratégie Last-Write-Wins: la version avec le timestamp le plus récent gagne
        if (source.getUpdatedAt().isAfter(target.getUpdatedAt())) {
            logger.debug("Source gagne (plus récent): {} > {}", 
                        source.getUpdatedAt(), target.getUpdatedAt());
            return source;
        } else {
            logger.debug("Target gagne (plus récent): {} >= {}", 
                        target.getUpdatedAt(), source.getUpdatedAt());
            return target;
        }
    }
    
    /**
     * Récupère le repository pour une région donnée
     * @param region nom de la région
     * @return repository correspondant
     */
    private VenteRepository getRepositoryForRegion(String region) {
        switch (region.toUpperCase()) {
            case "DAKAR":
                return multiVenteService.getAllRepositories().get(0);
            case "THIES":
                return multiVenteService.getAllRepositories().get(1);
            case "STLOUIS":
                return multiVenteService.getAllRepositories().get(2);
            default:
                throw new IllegalArgumentException("Région non reconnue: " + region);
        }
    }
    
    /**
     * Enregistre une activité de synchronisation dans les logs
     * @param activity description de l'activité
     * @param details détails de l'activité
     */
    private void logSyncActivity(String activity, String details) {
        logger.info("SYNC_ACTIVITY: {} - {}", activity, details);
    }
    
    /**
     * Récupère l'historique des résolutions de conflits
     * @return liste des résolutions de conflits
     */
    public List<ConflictResolution> getConflictHistory() {
        return new ArrayList<>(conflictHistory);
    }
    
    /**
     * Efface l'historique des conflits
     */
    public void clearConflictHistory() {
        conflictHistory.clear();
        logger.info("Historique des conflits effacé");
    }
    
    /**
     * Active ou désactive la synchronisation
     * @param enabled true pour activer, false pour désactiver
     */
    public void setSyncEnabled(boolean enabled) {
        this.syncEnabled = enabled;
        logger.info("Synchronisation {}", enabled ? "activée" : "désactivée");
    }
    
    /**
     * Vérifie si la synchronisation est activée
     * @return true si activée
     */
    public boolean isSyncEnabled() {
        return syncEnabled;
    }
    
    /**
     * Récupère le rapport de santé des bases de données
     * @return rapport de santé
     */
    public DatabaseHealthReport getDatabaseHealthReport() {
        return healthChecker.generateHealthReport();
    }
    
    /**
     * Récupère le rapport de métriques de synchronisation
     * @return rapport de métriques
     */
    public SyncMetricsReport getSyncMetricsReport() {
        return syncMetrics.generateReport();
    }
    
    /**
     * Remet à zéro les métriques de synchronisation
     */
    public void resetMetrics() {
        syncMetrics.reset();
        logger.info("Métriques de synchronisation remises à zéro");
    }
    
    /**
     * Vérifie la disponibilité d'une région spécifique
     * @param region nom de la région
     * @return true si la région est disponible
     */
    public boolean isRegionAvailable(String region) {
        return healthChecker.isDatabaseAvailable(region);
    }
    
    /**
     * Force une vérification de santé de toutes les bases
     * @return statut de santé de chaque région
     */
    public Map<String, Boolean> forceHealthCheck() {
        logger.info("Vérification forcée de la santé des bases de données");
        return healthChecker.checkAllDatabases();
    }
}