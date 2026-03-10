package com.wade.boutique.repository;

import com.wade.boutique.entity.Boutique;
import com.wade.boutique.enums.StatutBoutique;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BoutiqueRepository extends JpaRepository<Boutique, Long> {

    Optional<Boutique> findByProprietaireId(Long proprietaireId);

    Page<Boutique> findByStatut(StatutBoutique statut, Pageable pageable);

    Page<Boutique> findByVilleIgnoreCase(String ville, Pageable pageable);

    Page<Boutique> findByStatutAndVilleIgnoreCase(StatutBoutique statut, String ville, Pageable pageable);

    @Query("SELECT b FROM Boutique b WHERE LOWER(b.nom) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(b.proprietaireNom) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Boutique> searchBoutiques(@Param("search") String search, Pageable pageable);

    long countByStatut(StatutBoutique statut);

    List<Boutique> findByStatut(StatutBoutique statut);
}
