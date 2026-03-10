package com.wade.product.repository;

import com.wade.product.entity.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// ─── CategorieRepository ─────────────────────────────────────────
@Repository
public interface CategorieRepository extends JpaRepository<com.wade.product.entity.Categorie, Long> {
    List<com.wade.product.entity.Categorie> findByBoutiqueId(Long boutiqueId);
    boolean existsByNomIgnoreCaseAndBoutiqueId(String nom, Long boutiqueId);
}

// ─── ProduitRepository ───────────────────────────────────────────
@Repository
public interface ProduitRepository extends JpaRepository<com.wade.product.entity.Produit, Long> {

    Page<com.wade.product.entity.Produit> findByBoutiqueIdAndActifTrue(Long boutiqueId, Pageable pageable);

    Page<com.wade.product.entity.Produit> findByBoutiqueIdAndCategorieIdAndActifTrue(
            Long boutiqueId, Long categorieId, Pageable pageable);

    @Query("SELECT p FROM Produit p WHERE p.boutiqueId = :boutiqueId AND p.actif = true " +
           "AND (LOWER(p.nom) LIKE LOWER(CONCAT('%',:search,'%')) " +
           "OR p.codeBarre = :search)")
    Page<com.wade.product.entity.Produit> searchProduits(
            @Param("boutiqueId") Long boutiqueId,
            @Param("search") String search, Pageable pageable);

    long countByBoutiqueIdAndActifTrue(Long boutiqueId);
}

// ─── StockRepository ─────────────────────────────────────────────
@Repository
public interface StockRepository extends JpaRepository<com.wade.product.entity.Stock, Long> {

    Optional<com.wade.product.entity.Stock> findByProduitId(Long produitId);

    @Query("SELECT s FROM Stock s WHERE s.produit.boutiqueId = :boutiqueId " +
           "AND s.quantite <= s.quantiteMinAlerte AND s.produit.actif = true")
    List<com.wade.product.entity.Stock> findProduitsEnAlerte(@Param("boutiqueId") Long boutiqueId);

    @Query("SELECT s FROM Stock s WHERE s.produit.boutiqueId = :boutiqueId " +
           "AND s.quantite = 0 AND s.produit.actif = true")
    List<com.wade.product.entity.Stock> findProduitsEnRupture(@Param("boutiqueId") Long boutiqueId);
}

// ─── MouvementStockRepository ────────────────────────────────────
@Repository
public interface MouvementStockRepository extends JpaRepository<MouvementStock, Long> {

    Page<MouvementStock> findByBoutiqueIdOrderByCreatedAtDesc(Long boutiqueId, Pageable pageable);

    Page<MouvementStock> findByProduitIdOrderByCreatedAtDesc(Long produitId, Pageable pageable);
}
