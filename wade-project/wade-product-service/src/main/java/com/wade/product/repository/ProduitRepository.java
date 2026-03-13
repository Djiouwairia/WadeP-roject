package com.wade.product.repository;

import com.wade.product.entity.Produit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProduitRepository extends JpaRepository<Produit, Long> {

    Page<Produit> findByBoutiqueIdAndActifTrue(Long boutiqueId, Pageable pageable);

    Page<Produit> findByBoutiqueIdAndCategorieIdAndActifTrue(
            Long boutiqueId, Long categorieId, Pageable pageable);

    @Query("SELECT p FROM Produit p WHERE p.boutiqueId = :boutiqueId AND p.actif = true " +
            "AND (LOWER(p.nom) LIKE LOWER(CONCAT('%',:search,'%')) " +
            "OR p.codeBarre = :search)")
    Page<Produit> searchProduits(
            @Param("boutiqueId") Long boutiqueId,
            @Param("search") String search, Pageable pageable);

    long countByBoutiqueIdAndActifTrue(Long boutiqueId);
}
