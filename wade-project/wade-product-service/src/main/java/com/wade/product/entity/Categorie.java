package com.wade.product.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// ─── Categorie ───────────────────────────────────────────────────
@Entity
@Table(name = "categories", uniqueConstraints = @UniqueConstraint(columnNames = {"nom", "boutique_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Categorie {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(name = "boutique_id", nullable = false)
    private Long boutiqueId;

    private String description;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}

// ─── Produit ─────────────────────────────────────────────────────
@Entity
@Table(name = "produits")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Produit {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categorie_id")
    public Categorie categorie;

    @Column(name = "boutique_id", nullable = false)
    private Long boutiqueId;

    @Column(name = "prix_achat", precision = 12, scale = 2)
    private BigDecimal prixAchat;

    @Column(name = "prix_vente", nullable = false, precision = 12, scale = 2)
    private BigDecimal prixVente;

    private String description;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "code_barre")
    private String codeBarre;

    @Builder.Default
    private boolean actif = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

// ─── Stock ───────────────────────────────────────────────────────
@Entity
@Table(name = "stocks")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Stock {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produit_id", unique = true)
    private Produit produit;

    @Column(nullable = false)
    @Builder.Default
    private int quantite = 0;

    @Column(name = "quantite_min_alerte")
    @Builder.Default
    private int quantiteMinAlerte = 5;

    @Column(name = "derniere_mise_a_jour")
    private LocalDateTime derniereMiseAJour;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
