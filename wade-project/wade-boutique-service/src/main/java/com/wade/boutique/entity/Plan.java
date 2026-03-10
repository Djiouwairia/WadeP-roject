package com.wade.boutique.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "plans")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Plan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nom; // Basique, Standard, Premium

    @Column(name = "prix_mensuel", nullable = false, precision = 12, scale = 2)
    private BigDecimal prixMensuel;

    @Column(name = "max_points_vente")
    @Builder.Default
    private int maxPointsVente = 1;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "plan_fonctionnalites", joinColumns = @JoinColumn(name = "plan_id"))
    @Column(name = "fonctionnalite")
    @Builder.Default
    private List<String> fonctionnalites = new ArrayList<>();

    @Column(nullable = false)
    @Builder.Default
    private boolean actif = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
