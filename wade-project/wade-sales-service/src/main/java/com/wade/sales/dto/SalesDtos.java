package com.wade.sales.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class SalesDtos {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class VenteItemRequest {
        @NotNull private Long produitId;
        @NotBlank private String produitNom;
        @Positive private int quantite;
        @NotNull @Positive private BigDecimal prixUnitaire;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CreateVenteRequest {
        @NotNull private Long boutiqueId;
        @NotNull private Long gestionnaireId;
        @NotBlank private String gestionnaireNom;

        @NotEmpty(message = "La vente doit contenir au moins un produit")
        private List<VenteItemRequest> items;

        @NotNull private String methodePaiement; // ESPECES, WAVE, ORANGE_MONEY, CARTE

        private BigDecimal remise;
        private BigDecimal montantRecu;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class AnnulerVenteRequest {
        @NotBlank private String motif;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class VenteItemResponse {
        private Long id;
        private Long produitId;
        private String produitNom;
        private int quantite;
        private BigDecimal prixUnitaire;
        private BigDecimal sousTotal;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class VenteResponse {
        private Long id;
        private Long boutiqueId;
        private Long gestionnaireId;
        private String gestionnaireNom;
        private List<VenteItemResponse> items;
        private BigDecimal total;
        private BigDecimal remise;
        private BigDecimal totalNet;
        private String methodePaiement;
        private BigDecimal montantRecu;
        private BigDecimal monnaieRendue;
        private String statut;
        private String motifAnnulation;
        private LocalDateTime createdAt;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class RapportJournalierResponse {
        private LocalDate date;
        private long nombreVentes;
        private BigDecimal chiffreAffaires;
        private BigDecimal beneficeEstime;
        private List<VenteResponse> dernieresVentes;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class RapportHebdomadaireResponse {
        private LocalDate dateDebut;
        private LocalDate dateFin;
        private BigDecimal totalSemaine;
        private long nombreVentes;
        private List<VenteParJour> ventesParJour;
        private List<TopProduit> topProduits;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class VenteParJour {
        private String jour;
        private BigDecimal montant;
        private long nombre;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class TopProduit {
        private Long produitId;
        private String nom;
        private long qteTotale;
        private BigDecimal caTotale;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class DashboardOwnerResponse {
        private BigDecimal ventesAujourdhui;
        private long nombreVentesAujourdhui;
        private BigDecimal ventesHier;
        private BigDecimal ventesSemaine;
        private BigDecimal ventesMois;
        private List<VenteParJour> ventesHebdo;
        private List<TopProduit> topProduits;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ApiResponse<T> {
        private boolean success;
        private String message;
        private T data;
        private LocalDateTime timestamp;

        public static <T> ApiResponse<T> ok(String message, T data) {
            return ApiResponse.<T>builder().success(true).message(message)
                    .data(data).timestamp(LocalDateTime.now()).build();
        }
        public static <T> ApiResponse<T> ok(T data) { return ok("Succès", data); }
        public static <T> ApiResponse<T> error(String message) {
            return ApiResponse.<T>builder().success(false).message(message)
                    .timestamp(LocalDateTime.now()).build();
        }
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PageResponse<T> {
        private List<T> content;
        private int page, size, totalPages;
        private long totalElements;
        private boolean last;
    }
}
