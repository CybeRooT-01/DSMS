package com.example.dsms.service;

import com.example.dsms.entity.Vente;
import com.example.dsms.repository.VenteRepository;
import com.example.dsms.repository.VenteRepositoryDakar;
import com.example.dsms.repository.VenteRepositoryStl;
import com.example.dsms.repository.VenteRepositoryThies;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Service central pour gérer les opérations CRUD sur toutes les régions
 * Permet de sauvegarder, récupérer et gérer les ventes de manière unifiée
 */
@Service
public class MultiVenteService {
    
    private static final Logger logger = LoggerFactory.getLogger(MultiVenteService.class);
    
    private final VenteRepositoryDakar dakarRepository;
    private final VenteRepositoryThies thiesRepository;
    private final VenteRepositoryStl stlRepository;
    
    @Autowired
    public MultiVenteService(VenteRepositoryDakar dakarRepository, 
                           VenteRepositoryThies thiesRepository, 
                           VenteRepositoryStl stlRepository) {
        this.dakarRepository = dakarRepository;
        this.thiesRepository = thiesRepository;
        this.stlRepository = stlRepository;
    }
    
    /**
     * Sauvegarde une vente dans la région spécifiée
     * @param vente la vente à sauvegarder
     * @param region la région cible ("DAKAR", "THIES", "STLOUIS")
     * @return la vente sauvegardée
     * @throws IllegalArgumentException si la région n'est pas reconnue
     */
    public Vente saveToRegion(Vente vente, String region) {
        logger.debug("Sauvegarde de la vente {} dans la région {}", vente.getId(), region);
        
        VenteRepository repository = getRepositoryForRegion(region);
        
        // S'assurer que la région de la vente correspond à la région cible
        vente.setRegion(region);
        
        Vente savedVente = repository.save(vente);
        logger.info("Vente {} sauvegardée avec succès dans la région {}", savedVente.getId(), region);
        
        return savedVente;
    }
    
    /**
     * Récupère toutes les ventes d'une région spécifique
     * @param region la région à interroger ("DAKAR", "THIES", "STLOUIS")
     * @return liste des ventes de la région
     * @throws IllegalArgumentException si la région n'est pas reconnue
     */
    public List<Vente> findByRegion(String region) {
        logger.debug("Récupération des ventes pour la région {}", region);
        
        VenteRepository repository = getRepositoryForRegion(region);
        List<Vente> ventes = repository.findByRegion(region);
        
        logger.debug("Trouvé {} ventes dans la région {}", ventes.size(), region);
        return ventes;
    }
    
    /**
     * Récupère toutes les ventes de toutes les régions (vue consolidée)
     * @return liste consolidée de toutes les ventes
     */
    public List<Vente> findAll() {
        logger.debug("Récupération de toutes les ventes de toutes les régions");
        
        List<Vente> allVentes = new ArrayList<>();
        
        try {
            allVentes.addAll(dakarRepository.findAll());
            logger.debug("Ajouté {} ventes de Dakar", dakarRepository.count());
        } catch (Exception e) {
            logger.warn("Erreur lors de la récupération des ventes de Dakar: {}", e.getMessage());
        }
        
        try {
            allVentes.addAll(thiesRepository.findAll());
            logger.debug("Ajouté {} ventes de Thiès", thiesRepository.count());
        } catch (Exception e) {
            logger.warn("Erreur lors de la récupération des ventes de Thiès: {}", e.getMessage());
        }
        
        try {
            allVentes.addAll(stlRepository.findAll());
            logger.debug("Ajouté {} ventes de Saint-Louis", stlRepository.count());
        } catch (Exception e) {
            logger.warn("Erreur lors de la récupération des ventes de Saint-Louis: {}", e.getMessage());
        }
        
        logger.info("Récupéré {} ventes au total de toutes les régions", allVentes.size());
        return allVentes;
    }
    
    /**
     * Supprime une vente d'une région spécifique
     * @param id l'identifiant de la vente à supprimer
     * @param region la région où supprimer la vente
     * @throws IllegalArgumentException si la région n'est pas reconnue
     */
    public void deleteFromRegion(UUID id, String region) {
        logger.debug("Suppression de la vente {} de la région {}", id, region);
        
        VenteRepository repository = getRepositoryForRegion(region);
        
        if (repository.existsById(id)) {
            repository.deleteById(id);
            logger.info("Vente {} supprimée avec succès de la région {}", id, region);
        } else {
            logger.warn("Vente {} non trouvée dans la région {}", id, region);
        }
    }
    
    /**
     * Récupère le repository approprié pour une région donnée
     * @param region la région ("DAKAR", "THIES", "STLOUIS")
     * @return le repository correspondant
     * @throws IllegalArgumentException si la région n'est pas reconnue
     */
    private VenteRepository getRepositoryForRegion(String region) {
        if (region == null) {
            throw new IllegalArgumentException("La région ne peut pas être null");
        }
        
        switch (region.toUpperCase()) {
            case "DAKAR":
                return dakarRepository;
            case "THIES":
                return thiesRepository;
            case "STLOUIS":
                return stlRepository;
            default:
                throw new IllegalArgumentException("Région non reconnue: " + region + 
                    ". Les régions supportées sont: DAKAR, THIES, STLOUIS");
        }
    }
    
    /**
     * Récupère la liste de tous les repositories
     * Utilisé pour les opérations de synchronisation
     * @return liste de tous les repositories
     */
    public List<VenteRepository> getAllRepositories() {
        return Arrays.asList(dakarRepository, thiesRepository, stlRepository);
    }
    
    /**
     * Récupère les noms de toutes les régions supportées
     * @return liste des noms de régions
     */
    public List<String> getSupportedRegions() {
        return Arrays.asList("DAKAR", "THIES", "STLOUIS");
    }
    
    /**
     * Compte le nombre total de ventes dans toutes les régions
     * @return nombre total de ventes
     */
    public long countAll() {
        long total = 0;
        
        try {
            total += dakarRepository.count();
        } catch (Exception e) {
            logger.warn("Erreur lors du comptage des ventes de Dakar: {}", e.getMessage());
        }
        
        try {
            total += thiesRepository.count();
        } catch (Exception e) {
            logger.warn("Erreur lors du comptage des ventes de Thiès: {}", e.getMessage());
        }
        
        try {
            total += stlRepository.count();
        } catch (Exception e) {
            logger.warn("Erreur lors du comptage des ventes de Saint-Louis: {}", e.getMessage());
        }
        
        return total;
    }
}