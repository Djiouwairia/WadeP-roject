package com.wade.sales.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// ─── Enums ───────────────────────────────────────────────────────
enum StatutVente { VALIDE, ANNULE }
enum MethodePaiementVente { ESPECES, WAVE, ORANGE_MONEY, CARTE }

// ─── Vente ───────────────────────────────────────────────────────
@Entity
@Table(name = "ventes")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Vente {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "boutique_id", nullable = false)
    private Long boutiqueId;

    @Column(name = "gestionnaire_id", nullable = false)
    private Long gestionnaireId;

    @Column(name = "gestionnaire_nom")
    private String gestionnaireNom;

    @OneToMany(mappedBy = "vente", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @Builder.Default
    private List<VenteItem> items = new ArrayList<>();

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    @Column(precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal remise = BigDecimal.ZERO;

    @Column(name = "total_net", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalNet;

    @Enumerated(EnumType.STRING)
    @Column(name = "methode_paiement", nullable = false)
    private MethodePaiementVente methodePaiement;

    @Column(name = "montant_recu", precision = 12, scale = 2)
    private BigDecimal montantRecu;

    @Column(name = "monnaie_rendue", precision = 12, scale = 2)
    private BigDecimal monnaieRendue;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private StatutVente statut = StatutVente.VALIDE;

    @Column(name = "motif_annulation")
    private String motifAnnulation;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}

// ─── VenteItem ───────────────────────────────────────────────────
@Entity
@Table(name = "vente_items")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class VenteItem {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vente_id", nullable = false)
    private Vente vente;

    @Column(name = "produit_id", nullable = false)
    private Long produitId;

    @Column(name = "produit_nom", nullable = false)
    private String produitNom;

    @Column(nullable = false)
    private int quantite;

    @Column(name = "prix_unitaire", nullable = false, precision = 12, scale = 2)
    private BigDecimal prixUnitaire;

    @Column(name = "sous_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal sousTotal;
}
