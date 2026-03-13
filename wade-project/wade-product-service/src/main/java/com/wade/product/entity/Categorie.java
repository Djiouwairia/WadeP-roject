package com.wade.product.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "categories", uniqueConstraints = @UniqueConstraint(columnNames = { "nom", "boutique_id" }))
public class Categorie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(name = "boutique_id", nullable = false)
    private Long boutiqueId;

    private String description;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public Categorie() {
    }

    public Categorie(Long id, String nom, Long boutiqueId, String description) {
        this.id = id;
        this.nom = nom;
        this.boutiqueId = boutiqueId;
        this.description = description;
    }

    public static CategorieBuilder builder() {
        return new CategorieBuilder();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public Long getBoutiqueId() {
        return boutiqueId;
    }

    public void setBoutiqueId(Long boutiqueId) {
        this.boutiqueId = boutiqueId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public static class CategorieBuilder {
        private Long id;
        private String nom;
        private Long boutiqueId;
        private String description;

        public CategorieBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public CategorieBuilder nom(String nom) {
            this.nom = nom;
            return this;
        }

        public CategorieBuilder boutiqueId(Long boutiqueId) {
            this.boutiqueId = boutiqueId;
            return this;
        }

        public CategorieBuilder description(String description) {
            this.description = description;
            return this;
        }

        public Categorie build() {
            return new Categorie(id, nom, boutiqueId, description);
        }
    }
}
