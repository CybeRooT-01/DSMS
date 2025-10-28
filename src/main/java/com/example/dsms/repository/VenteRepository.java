package com.example.dsms.repository;

import com.example.dsms.entity.Vente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@NoRepositoryBean
public interface VenteRepository extends JpaRepository<Vente, UUID> {

    List<Vente> findByRegion(String region);
    List<Vente> findByUpdatedAtAfter(LocalDateTime timestamp);
    Optional<Vente> findTopByOrderByUpdatedAtDesc();
}