package com.wade.product.repository;

import com.wade.product.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {

    Optional<Stock> findByProduitId(Long produitId);

    @Query("SELECT s FROM Stock s WHERE s.produit.boutiqueId = :boutiqueId " +
            "AND s.quantite <= s.quantiteMinAlerte AND s.produit.actif = true")
    List<Stock> findProduitsEnAlerte(@Param("boutiqueId") Long boutiqueId);

    @Query("SELECT s FROM Stock s WHERE s.produit.boutiqueId = :boutiqueId " +
            "AND s.quantite = 0 AND s.produit.actif = true")
    List<Stock> findProduitsEnRupture(@Param("boutiqueId") Long boutiqueId);
}
