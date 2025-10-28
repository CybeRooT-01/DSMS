package com.example.dsms.repository;

import com.example.dsms.entity.Vente;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Repository
@Qualifier("thiesRepository")
@Transactional("thiesTransactionManager")
public interface VenteRepositoryThies extends VenteRepository {
    // Cette interface hérite de toutes les méthodes de VenteRepository
    // Elle sera automatiquement liée à l'EntityManager Thiès via la configuration
}