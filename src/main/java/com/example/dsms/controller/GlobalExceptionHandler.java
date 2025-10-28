package com.example.dsms.controller;

import com.example.dsms.service.SyncException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Gestionnaire global des exceptions pour l'application web
 * Gère les erreurs de base de données, de synchronisation et de validation
 */
@ControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    

    @ExceptionHandler(DataAccessException.class)
    public String handleDatabaseError(Model model, DataAccessException e) {
        logger.error("Erreur de base de données", e);
        
        model.addAttribute("errorTitle", "Erreur de base de données");
        model.addAttribute("errorMessage", 
            "Une erreur s'est produite lors de l'accès à la base de données. " +
            "Veuillez vérifier que toutes les bases de données régionales sont accessibles.");
        model.addAttribute("errorDetails", e.getMessage());
        
        return "error";
    }
    

    @ExceptionHandler(SyncException.class)
    public String handleSyncError(Model model, SyncException e) {
        logger.error("Erreur de synchronisation", e);
        
        model.addAttribute("errorTitle", "Erreur de synchronisation");
        model.addAttribute("errorMessage", 
            "Une erreur s'est produite lors de la synchronisation des données entre les régions.");
        model.addAttribute("errorDetails", e.getMessage());
        
        return "error";
    }
    

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleValidationError(RedirectAttributes redirectAttributes, IllegalArgumentException e) {
        logger.warn("Erreur de validation: {}", e.getMessage());
        
        redirectAttributes.addFlashAttribute("error", 
            "Erreur de validation: " + e.getMessage());
        
        return "redirect:/";
    }
    

    @ExceptionHandler(Exception.class)
    public String handleGenericError(Model model, Exception e) {
        logger.error("Erreur inattendue", e);
        
        model.addAttribute("errorTitle", "Erreur inattendue");
        model.addAttribute("errorMessage", 
            "Une erreur inattendue s'est produite. Veuillez réessayer ou contacter l'administrateur.");
        model.addAttribute("errorDetails", e.getMessage());
        
        return "error";
    }
}
