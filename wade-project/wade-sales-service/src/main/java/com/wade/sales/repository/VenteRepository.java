package com.wade.sales.repository;

import com.wade.sales.entity.Vente;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VenteRepository extends JpaRepository<Vente, Long> {

       Page<Vente> findByBoutiqueIdOrderByCreatedAtDesc(Long boutiqueId, Pageable pageable);

       Page<Vente> findByBoutiqueIdAndGestionnaireIdOrderByCreatedAtDesc(
                     Long boutiqueId, Long gestionnaireId, Pageable pageable);

       @Query("SELECT COALESCE(SUM(v.totalNet), 0) FROM Vente v " +
                     "WHERE v.boutiqueId = :boutiqueId AND v.statut = 'VALIDE' " +
                     "AND v.createdAt BETWEEN :debut AND :fin")
       BigDecimal sumVentesPeriode(@Param("boutiqueId") Long boutiqueId,
                     @Param("debut") LocalDateTime debut,
                     @Param("fin") LocalDateTime fin);

       @Query("SELECT COUNT(v) FROM Vente v WHERE v.boutiqueId = :boutiqueId " +
                     "AND v.statut = 'VALIDE' AND v.createdAt BETWEEN :debut AND :fin")
       long countVentesPeriode(@Param("boutiqueId") Long boutiqueId,
                     @Param("debut") LocalDateTime debut,
                     @Param("fin") LocalDateTime fin);

       // Ventes par jour pour le rapport hebdomadaire
       @Query(value = "SELECT DATE(created_at) as jour, SUM(total_net) as total " +
                     "FROM ventes WHERE boutique_id = :boutiqueId AND statut = 'VALIDE' " +
                     "AND created_at >= :depuis GROUP BY DATE(created_at) ORDER BY DATE(created_at)", nativeQuery = true)
       List<Object[]> ventesParJour(@Param("boutiqueId") Long boutiqueId,
                     @Param("depuis") LocalDateTime depuis);

       // Top produits vendus
       @Query(value = "SELECT vi.produit_id, vi.produit_nom, SUM(vi.quantite) as qte_totale, " +
                     "SUM(vi.sous_total) as ca_total FROM vente_items vi " +
                     "JOIN ventes v ON vi.vente_id = v.id " +
                     "WHERE v.boutique_id = :boutiqueId AND v.statut = 'VALIDE' " +
                     "AND v.created_at >= :depuis " +
                     "GROUP BY vi.produit_id, vi.produit_nom " +
                     "ORDER BY qte_totale DESC", nativeQuery = true)
       List<Object[]> topProduits(@Param("boutiqueId") Long boutiqueId,
                     @Param("depuis") LocalDateTime depuis,
                     Pageable pageable);
}
