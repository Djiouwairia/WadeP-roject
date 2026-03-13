package com.wade.product.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "mouvements_stock")
public class MouvementStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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
    private Long referenceVente;

    @Column(name = "user_id")
    private Long userId;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public MouvementStock() {
    }

    public MouvementStock(Long id, Long produitId, Long boutiqueId, MouvementType type, int quantite, int quantiteAvant,
            int quantiteApres, String motif, Long referenceVente, Long userId) {
        this.id = id;
        this.produitId = produitId;
        this.boutiqueId = boutiqueId;
        this.type = type;
        this.quantite = quantite;
        this.quantiteAvant = quantiteAvant;
        this.quantiteApres = quantiteApres;
        this.motif = motif;
        this.referenceVente = referenceVente;
        this.userId = userId;
    }

    public static MouvementStockBuilder builder() {
        return new MouvementStockBuilder();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProduitId() {
        return produitId;
    }

    public void setProduitId(Long produitId) {
        this.produitId = produitId;
    }

    public Long getBoutiqueId() {
        return boutiqueId;
    }

    public void setBoutiqueId(Long boutiqueId) {
        this.boutiqueId = boutiqueId;
    }

    public MouvementType getType() {
        return type;
    }

    public void setType(MouvementType type) {
        this.type = type;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public int getQuantiteAvant() {
        return quantiteAvant;
    }

    public void setQuantiteAvant(int quantiteAvant) {
        this.quantiteAvant = quantiteAvant;
    }

    public int getQuantiteApres() {
        return quantiteApres;
    }

    public void setQuantiteApres(int quantiteApres) {
        this.quantiteApres = quantiteApres;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public Long getReferenceVente() {
        return referenceVente;
    }

    public void setReferenceVente(Long referenceVente) {
        this.referenceVente = referenceVente;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public static class MouvementStockBuilder {
        private Long id;
        private Long produitId;
        private Long boutiqueId;
        private MouvementType type;
        private int quantite;
        private int quantiteAvant;
        private int quantiteApres;
        private String motif;
        private Long referenceVente;
        private Long userId;

        public MouvementStockBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public MouvementStockBuilder produitId(Long produitId) {
            this.produitId = produitId;
            return this;
        }

        public MouvementStockBuilder boutiqueId(Long boutiqueId) {
            this.boutiqueId = boutiqueId;
            return this;
        }

        public MouvementStockBuilder type(MouvementType type) {
            this.type = type;
            return this;
        }

        public MouvementStockBuilder quantite(int quantite) {
            this.quantite = quantite;
            return this;
        }

        public MouvementStockBuilder quantiteAvant(int quantiteAvant) {
            this.quantiteAvant = quantiteAvant;
            return this;
        }

        public MouvementStockBuilder quantiteApres(int quantiteApres) {
            this.quantiteApres = quantiteApres;
            return this;
        }

        public MouvementStockBuilder motif(String motif) {
            this.motif = motif;
            return this;
        }

        public MouvementStockBuilder referenceVente(Long referenceVente) {
            this.referenceVente = referenceVente;
            return this;
        }

        public MouvementStockBuilder userId(Long userId) {
            this.userId = userId;
            return this;
        }

        public MouvementStock build() {
            return new MouvementStock(id, produitId, boutiqueId, type, quantite, quantiteAvant, quantiteApres, motif,
                    referenceVente, userId);
        }
    }
}
