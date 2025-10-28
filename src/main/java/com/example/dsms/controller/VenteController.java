package com.example.dsms.controller;

import com.example.dsms.entity.Vente;
import com.example.dsms.service.MultiVenteService;
import com.example.dsms.service.SyncResult;
import com.example.dsms.service.SyncService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;


@Controller
public class VenteController {
    
    private static final Logger logger = LoggerFactory.getLogger(VenteController.class);
    
    private final MultiVenteService multiVenteService;
    private final SyncService syncService;
    
    @Autowired
    public VenteController(MultiVenteService multiVenteService, SyncService syncService) {
        this.multiVenteService = multiVenteService;
        this.syncService = syncService;
    }
    
    /**
     * Affiche la page principale avec la liste consolidée des ventes
     * @param model modèle pour la vue
     * @return nom de la vue Thymeleaf
     */
    @GetMapping("/")
    public String index(Model model) {
        logger.debug("Affichage de la page principale");
        
        try {
            // Récupérer toutes les ventes de toutes les régions
            List<Vente> ventes = multiVenteService.findAll();
            
            // Ajouter les données au modèle
            model.addAttribute("ventes", ventes);
            model.addAttribute("totalVentes", ventes.size());
            model.addAttribute("regions", multiVenteService.getSupportedRegions());
            model.addAttribute("nouvelleVente", new Vente());
            
            // Ajouter les statistiques par région
            long dakarCount = ventes.stream().filter(v -> "DAKAR".equals(v.getRegion())).count();
            long thiesCount = ventes.stream().filter(v -> "THIES".equals(v.getRegion())).count();
            long stlouisCount = ventes.stream().filter(v -> "STLOUIS".equals(v.getRegion())).count();
            
            model.addAttribute("dakarCount", dakarCount);
            model.addAttribute("thiesCount", thiesCount);
            model.addAttribute("stlouisCount", stlouisCount);
            
            logger.info("Page principale affichée avec {} ventes", ventes.size());
            
        } catch (Exception e) {
            logger.error("Erreur lors du chargement de la page principale", e);
            model.addAttribute("error", "Erreur lors du chargement des données: " + e.getMessage());
            model.addAttribute("ventes", List.of());
            model.addAttribute("regions", multiVenteService.getSupportedRegions());
            model.addAttribute("nouvelleVente", new Vente());
        }
        
        return "index";
    }
    
    /**
     * Traite l'ajout d'une nouvelle vente
     * @param vente vente à ajouter
     * @param bindingResult résultat de la validation
     * @param redirectAttributes attributs pour le message flash
     * @return redirection vers la page principale
     */
    @PostMapping("/ventes")
    public String addVente(@Valid @ModelAttribute Vente vente, 
                          BindingResult bindingResult,
                          RedirectAttributes redirectAttributes) {
        logger.debug("Ajout d'une nouvelle vente: {}", vente);
        
        try {
            // Vérifier les erreurs de validation
            if (bindingResult.hasErrors()) {
                String errorMessage = bindingResult.getAllErrors().stream()
                    .map(error -> error.getDefaultMessage())
                    .findFirst()
                    .orElse("Erreur de validation");
                
                redirectAttributes.addFlashAttribute("error", errorMessage);
                return "redirect:/";
            }
            
            // Valider les données supplémentaires
            if (vente.getDateVente() == null) {
                vente.setDateVente(LocalDate.now());
            }
            
            // Sauvegarder la vente dans la région spécifiée
            Vente savedVente = multiVenteService.saveToRegion(vente, vente.getRegion());
            
            redirectAttributes.addFlashAttribute("success", 
                "Vente ajoutée avec succès dans la région " + savedVente.getRegion());
            
            logger.info("Vente {} ajoutée avec succès dans la région {}", 
                       savedVente.getId(), savedVente.getRegion());
            
        } catch (IllegalArgumentException e) {
            logger.warn("Erreur de validation lors de l'ajout de vente: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            logger.error("Erreur lors de l'ajout de la vente", e);
            redirectAttributes.addFlashAttribute("error", 
                "Erreur lors de l'ajout de la vente: " + e.getMessage());
        }
        
        return "redirect:/";
    }
    
    /**
     * Déclenche une synchronisation manuelle
     * @param redirectAttributes attributs pour le message flash
     * @return redirection vers la page principale
     */
    @PostMapping("/sync")
    public String manualSync(RedirectAttributes redirectAttributes) {
        logger.info("Déclenchement de la synchronisation manuelle");
        
        try {
            SyncResult result = syncService.manualSync();
            
            if (result.hasErrors()) {
                redirectAttributes.addFlashAttribute("warning", 
                    String.format("Synchronisation terminée avec des erreurs: %d enregistrements synchronisés, %d conflits résolus, %d erreurs",
                        result.getRecordsSynced(), result.getConflictsResolved(), result.getErrorsEncountered()));
            } else {
                redirectAttributes.addFlashAttribute("success", 
                    String.format("Synchronisation réussie: %d enregistrements synchronisés, %d conflits résolus",
                        result.getRecordsSynced(), result.getConflictsResolved()));
            }
            
            logger.info("Synchronisation manuelle terminée: {}", result);
            
        } catch (Exception e) {
            logger.error("Erreur lors de la synchronisation manuelle", e);
            redirectAttributes.addFlashAttribute("error", 
                "Erreur lors de la synchronisation: " + e.getMessage());
        }
        
        return "redirect:/";
    }
    
    /**
     * API REST pour récupérer les ventes au format JSON (optionnel pour AJAX)
     * @return liste des ventes au format JSON
     */
    @GetMapping("/api/ventes")
    @ResponseBody
    public List<Vente> getVentesJson() {
        logger.debug("Récupération des ventes via API REST");
        return multiVenteService.findAll();
    }
}
