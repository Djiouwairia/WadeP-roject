package com.wade.product.repository;

import com.wade.product.entity.MouvementStock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MouvementStockRepository extends JpaRepository<MouvementStock, Long> {

    Page<MouvementStock> findByBoutiqueIdOrderByCreatedAtDesc(Long boutiqueId, Pageable pageable);

    Page<MouvementStock> findByProduitIdOrderByCreatedAtDesc(Long produitId, Pageable pageable);
}
