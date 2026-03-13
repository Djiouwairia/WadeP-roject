package com.wade.product.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "stocks")
public class Stock {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produit_id", unique = true)
    private Produit produit;

    @Column(nullable = false)
    private int quantite = 0;

    @Column(name = "quantite_min_alerte")
    private int quantiteMinAlerte = 5;

    @Column(name = "derniere_mise_a_jour")
    private LocalDateTime derniereMiseAJour;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Stock() {
    }

    public Stock(Long id, Produit produit, int quantite, int quantiteMinAlerte, LocalDateTime derniereMiseAJour) {
        this.id = id;
        this.produit = produit;
        this.quantite = quantite;
        this.quantiteMinAlerte = quantiteMinAlerte;
        this.derniereMiseAJour = derniereMiseAJour;
    }

    public static StockBuilder builder() {
        return new StockBuilder();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Produit getProduit() {
        return produit;
    }

    public void setProduit(Produit produit) {
        this.produit = produit;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public int getQuantiteMinAlerte() {
        return quantiteMinAlerte;
    }

    public void setQuantiteMinAlerte(int quantiteMinAlerte) {
        this.quantiteMinAlerte = quantiteMinAlerte;
    }

    public LocalDateTime getDerniereMiseAJour() {
        return derniereMiseAJour;
    }

    public void setDerniereMiseAJour(LocalDateTime derniereMiseAJour) {
        this.derniereMiseAJour = derniereMiseAJour;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public static class StockBuilder {
        private Long id;
        private Produit produit;
        private int quantite = 0;
        private int quantiteMinAlerte = 5;
        private LocalDateTime derniereMiseAJour;

        public StockBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public StockBuilder produit(Produit produit) {
            this.produit = produit;
            return this;
        }

        public StockBuilder quantite(int quantite) {
            this.quantite = quantite;
            return this;
        }

        public StockBuilder quantiteMinAlerte(int quantiteMinAlerte) {
            this.quantiteMinAlerte = quantiteMinAlerte;
            return this;
        }

        public StockBuilder derniereMiseAJour(LocalDateTime derniereMiseAJour) {
            this.derniereMiseAJour = derniereMiseAJour;
            return this;
        }

        public Stock build() {
            return new Stock(id, produit, quantite, quantiteMinAlerte, derniereMiseAJour);
        }
    }
}
