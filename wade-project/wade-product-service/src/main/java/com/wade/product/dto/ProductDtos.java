package com.wade.product.dto;

import com.wade.product.entity.MouvementType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class ProductDtos {

    // ─── REQUESTS ───────────────────────────────

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CreateCategorieRequest {
        @NotBlank private String nom;
        @NotNull  private Long boutiqueId;
        private String description;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CreateProduitRequest {
        @NotBlank(message = "Le nom du produit est obligatoire")
        private String nom;

        @NotNull private Long boutiqueId;
        private Long categorieId;

        private BigDecimal prixAchat;

        @NotNull(message = "Le prix de vente est obligatoire")
        @Positive(message = "Le prix de vente doit être positif")
        private BigDecimal prixVente;

        private String description;
        private String imageUrl;
        private String codeBarre;

        @Min(0) private int quantiteInitiale;
        @Min(0) private int quantiteMinAlerte;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class UpdateProduitRequest {
        private String nom;
        private Long categorieId;
        private BigDecimal prixAchat;
        private BigDecimal prixVente;
        private String description;
        private String imageUrl;
        private String codeBarre;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class MouvementStockRequest {
        @NotNull  private Long produitId;
        @NotNull  private Long boutiqueId;
        @NotNull  private MouvementType type;
        @NotNull @Positive private int quantite;
        private String motif;
        private Long referenceVente;
        private Long userId;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AjustementStockRequest {
        @NotNull  private Long boutiqueId;
        @NotNull  private Long userId;
        private List<AjustementItem> items;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class AjustementItem {
        private Long produitId;
        private int nouvelleQuantite;
        private String motif;
    }

    // ─── RESPONSES ──────────────────────────────

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CategorieResponse {
        private Long id;
        private String nom;
        private Long boutiqueId;
        private String description;
        private LocalDateTime createdAt;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class StockInfo {
        private Long id;
        private int quantite;
        private int quantiteMinAlerte;
        private boolean enAlerte;
        private boolean enRupture;
        private LocalDateTime derniereMiseAJour;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ProduitResponse {
        private Long id;
        private String nom;
        private CategorieResponse categorie;
        private Long boutiqueId;
        private BigDecimal prixAchat;
        private BigDecimal prixVente;
        private BigDecimal margePercent;
        private String description;
        private String imageUrl;
        private String codeBarre;
        private boolean actif;
        private StockInfo stock;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class MouvementResponse {
        private Long id;
        private Long produitId;
        private String produitNom;
        private Long boutiqueId;
        private MouvementType type;
        private int quantite;
        private int quantiteAvant;
        private int quantiteApres;
        private String motif;
        private Long referenceVente;
        private LocalDateTime createdAt;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class StockDashboardResponse {
        private long totalProduits;
        private long produitsActifs;
        private long produitsEnAlerte;
        private long produitsEnRupture;
        private List<ProduitResponse> alertes;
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
