package com.wade.boutique.repository;

import com.wade.boutique.entity.Paiement;
import com.wade.boutique.enums.StatutPaiement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    Page<Paiement> findByBoutiqueId(Long boutiqueId, Pageable pageable);

    Page<Paiement> findByStatut(StatutPaiement statut, Pageable pageable);

    @Query("SELECT COALESCE(SUM(p.montant), 0) FROM Paiement p " +
           "WHERE p.statut = 'CONFIRME' " +
           "AND p.createdAt BETWEEN :debut AND :fin")
    BigDecimal sumRevenusEntreDates(@Param("debut") LocalDateTime debut,
                                    @Param("fin") LocalDateTime fin);

    @Query("SELECT MONTH(p.createdAt) as mois, COALESCE(SUM(p.montant), 0) as total " +
           "FROM Paiement p WHERE p.statut = 'CONFIRME' " +
           "AND YEAR(p.createdAt) = :annee GROUP BY MONTH(p.createdAt)")
    List<Object[]> revenusParMois(@Param("annee") int annee);

    long countByStatut(StatutPaiement statut);
}
