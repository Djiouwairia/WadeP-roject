package com.wade.product.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "produits")
public class Produit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categorie_id")
    private Categorie categorie;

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

    private boolean actif = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Produit() {
    }

    public Produit(Long id, String nom, Categorie categorie, Long boutiqueId, BigDecimal prixAchat,
            BigDecimal prixVente, String description, String imageUrl, String codeBarre, boolean actif) {
        this.id = id;
        this.nom = nom;
        this.categorie = categorie;
        this.boutiqueId = boutiqueId;
        this.prixAchat = prixAchat;
        this.prixVente = prixVente;
        this.description = description;
        this.imageUrl = imageUrl;
        this.codeBarre = codeBarre;
        this.actif = actif;
    }

    public static ProduitBuilder builder() {
        return new ProduitBuilder();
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

    public Categorie getCategorie() {
        return categorie;
    }

    public void setCategorie(Categorie categorie) {
        this.categorie = categorie;
    }

    public Long getBoutiqueId() {
        return boutiqueId;
    }

    public void setBoutiqueId(Long boutiqueId) {
        this.boutiqueId = boutiqueId;
    }

    public BigDecimal getPrixAchat() {
        return prixAchat;
    }

    public void setPrixAchat(BigDecimal prixAchat) {
        this.prixAchat = prixAchat;
    }

    public BigDecimal getPrixVente() {
        return prixVente;
    }

    public void setPrixVente(BigDecimal prixVente) {
        this.prixVente = prixVente;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getCodeBarre() {
        return codeBarre;
    }

    public void setCodeBarre(String codeBarre) {
        this.codeBarre = codeBarre;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public static class ProduitBuilder {
        private Long id;
        private String nom;
        private Categorie categorie;
        private Long boutiqueId;
        private BigDecimal prixAchat;
        private BigDecimal prixVente;
        private String description;
        private String imageUrl;
        private String codeBarre;
        private boolean actif = true;

        public ProduitBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public ProduitBuilder nom(String nom) {
            this.nom = nom;
            return this;
        }

        public ProduitBuilder categorie(Categorie categorie) {
            this.categorie = categorie;
            return this;
        }

        public ProduitBuilder boutiqueId(Long boutiqueId) {
            this.boutiqueId = boutiqueId;
            return this;
        }

        public ProduitBuilder prixAchat(BigDecimal prixAchat) {
            this.prixAchat = prixAchat;
            return this;
        }

        public ProduitBuilder prixVente(BigDecimal prixVente) {
            this.prixVente = prixVente;
            return this;
        }

        public ProduitBuilder description(String description) {
            this.description = description;
            return this;
        }

        public ProduitBuilder imageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
            return this;
        }

        public ProduitBuilder codeBarre(String codeBarre) {
            this.codeBarre = codeBarre;
            return this;
        }

        public ProduitBuilder actif(boolean actif) {
            this.actif = actif;
            return this;
        }

        public Produit build() {
            return new Produit(id, nom, categorie, boutiqueId, prixAchat, prixVente, description, imageUrl, codeBarre,
                    actif);
        }
    }
}
