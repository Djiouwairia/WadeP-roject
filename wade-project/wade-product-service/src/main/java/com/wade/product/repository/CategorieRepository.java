package com.wade.product.repository;

import com.wade.product.entity.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategorieRepository extends JpaRepository<Categorie, Long> {
    List<Categorie> findByBoutiqueId(Long boutiqueId);

    boolean existsByNomIgnoreCaseAndBoutiqueId(String nom, Long boutiqueId);
}
