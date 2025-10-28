package com.example.dsms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "ventes")
public class Vente {
    
    @Id
    private UUID id;
    
    @Column(name = "date_vente", nullable = false)
    @NotNull(message = "La date de vente est obligatoire")
    @PastOrPresent(message = "La date de vente ne peut pas être dans le futur")
    private LocalDate dateVente;
    
    @Column(name = "montant", nullable = false)
    @NotNull(message = "Le montant est obligatoire")
    @Positive(message = "Le montant doit être supérieur à 0")
    private Double montant;
    
    @Column(name = "produit", nullable = false, length = 255)
    @NotBlank(message = "Le produit est obligatoire")
    @Size(min = 2, max = 255, message = "Le produit doit contenir entre 2 et 255 caractères")
    private String produit;
    
    @Column(name = "region", nullable = false, length = 50)
    @NotBlank(message = "La région est obligatoire")
    @Pattern(regexp = "DAKAR|THIES|STLOUIS", message = "La région doit être DAKAR, THIES ou STLOUIS")
    private String region;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    // Constructeurs
    public Vente() {
        this.id = UUID.randomUUID();
    }
    
    public Vente(LocalDate dateVente, Double montant, String produit, String region) {
        this();
        this.dateVente = dateVente;
        this.montant = montant;
        this.produit = produit;
        this.region = region;
    }
    
    // Méthodes de cycle de vie JPA
    @PrePersist
    @PreUpdate
    private void updateTimestamp() {
        this.updatedAt = LocalDateTime.now();
    }
    
    // Getters et Setters YEEEP manuellement cette fois-ci
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public LocalDate getDateVente() {
        return dateVente;
    }
    
    public void setDateVente(LocalDate dateVente) {
        this.dateVente = dateVente;
    }
    
    public Double getMontant() {
        return montant;
    }
    
    public void setMontant(Double montant) {
        this.montant = montant;
    }
    
    public String getProduit() {
        return produit;
    }
    
    public void setProduit(String produit) {
        this.produit = produit;
    }
    
    public String getRegion() {
        return region;
    }
    
    public void setRegion(String region) {
        this.region = region;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    // Méthodes equals et hashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Vente vente = (Vente) o;
        return Objects.equals(id, vente.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "Vente{" +
                "id=" + id +
                ", dateVente=" + dateVente +
                ", montant=" + montant +
                ", produit='" + produit + '\'' +
                ", region='" + region + '\'' +
                ", updatedAt=" + updatedAt +
                '}';
    }
}