package com.wade.boutique.repository;

import com.wade.boutique.entity.Abonnement;
import com.wade.boutique.entity.Boutique;
import com.wade.boutique.enums.StatutAbonnement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AbonnementRepository extends JpaRepository<Abonnement, Long> {

    Optional<Abonnement> findTopByBoutiqueOrderByCreatedAtDesc(Boutique boutique);

    Page<Abonnement> findByStatut(StatutAbonnement statut, Pageable pageable);

    List<Abonnement> findByStatutAndDateFinBefore(StatutAbonnement statut, LocalDate date);

    // Abonnements qui expirent dans N jours (pour notifications)
    @Query("SELECT a FROM Abonnement a WHERE a.statut = 'ACTIF' " +
           "AND a.dateFin = :dateExpiration")
    List<Abonnement> findExpiringOn(LocalDate dateExpiration);

    long countByStatut(StatutAbonnement statut);
}
