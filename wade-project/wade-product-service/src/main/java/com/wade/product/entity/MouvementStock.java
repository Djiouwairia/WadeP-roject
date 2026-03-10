package com.wade.product.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "mouvements_stock")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MouvementStock {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "produit_id", nullable = false)
    private Long produitId;

    @Column(name = "boutique_id", nullable = false)
    private Long boutiqueId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MouvementType type;

    @Column(nullable = false)
    private int quantite;

    @Column(name = "quantite_avant")
    private int quantiteAvant;

    @Column(name = "quantite_apres")
    private int quantiteApres;

    private String motif;

    @Column(name = "reference_vente")
    private Long referenceVente; // ID vente dans wade-sales-service

    @Column(name = "user_id")
    private Long userId; // qui a fait le mouvement

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
