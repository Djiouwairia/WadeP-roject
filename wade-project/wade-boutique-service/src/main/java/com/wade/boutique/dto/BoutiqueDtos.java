package com.wade.boutique.dto;

import com.wade.boutique.enums.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class BoutiqueDtos {

    // ─── REQUESTS ───

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CreateBoutiqueRequest {
        @NotBlank(message = "Le nom de la boutique est obligatoire")
        private String nom;

        @NotBlank(message = "Le nom du propriétaire est obligatoire")
        private String proprietaireNom;

        @NotNull(message = "L'ID du propriétaire est obligatoire")
        private Long proprietaireId;

        @Email private String email;

        @NotBlank(message = "Le téléphone est obligatoire")
        private String telephone;

        private String adresse;

        @NotBlank(message = "La ville est obligatoire")
        private String ville;

        private Long planInitialId; // null = essai gratuit
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class UpdateBoutiqueRequest {
        private String nom;
        private String telephone;
        private String adresse;
        private String ville;
        private String email;
        private String logoUrl;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class ChangerStatutRequest {
        @NotNull private StatutBoutique statut;
        private String motif;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CreateAbonnementRequest {
        @NotNull private Long boutiqueId;
        @NotNull private Long planId;
        @NotNull private LocalDate dateDebut;
        @NotNull private LocalDate dateFin;
        @NotNull private MethodePaiement methodePaiement;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CreatePaiementRequest {
        @NotNull private Long boutiqueId;
        private Long abonnementId;
        @NotNull @Positive private BigDecimal montant;
        @NotNull private MethodePaiement methode;
        private String reference;
        private String notes;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CreatePlanRequest {
        @NotBlank private String nom;
        @NotNull @Positive private BigDecimal prixMensuel;
        @Min(1) private int maxPointsVente;
        private List<String> fonctionnalites;
    }

    // ─── RESPONSES ───

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class BoutiqueResponse {
        private Long id;
        private String nom;
        private String proprietaireNom;
        private Long proprietaireId;
        private String email;
        private String telephone;
        private String ville;
        private String adresse;
        private String logoUrl;
        private StatutBoutique statut;
        private LocalDateTime dateInscription;
        private AbonnementResponse abonnementActuel;
        private LocalDateTime createdAt;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AbonnementResponse {
        private Long id;
        private Long boutiqueId;
        private String boutiqueNom;
        private PlanResponse plan;
        private LocalDate dateDebut;
        private LocalDate dateFin;
        private StatutAbonnement statut;
        private BigDecimal montant;
        private boolean essai;
        private LocalDateTime createdAt;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PlanResponse {
        private Long id;
        private String nom;
        private BigDecimal prixMensuel;
        private int maxPointsVente;
        private List<String> fonctionnalites;
        private boolean actif;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PaiementResponse {
        private Long id;
        private Long boutiqueId;
        private String boutiqueNom;
        private BigDecimal montant;
        private MethodePaiement methode;
        private StatutPaiement statut;
        private String reference;
        private LocalDateTime datePaiement;
        private LocalDateTime createdAt;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class DashboardAdminResponse {
        private long totalBoutiques;
        private long boutiquesActives;
        private long boutiquesSuspendues;
        private long abonnementsActifs;
        private long abonnementsEssai;
        private long abonnementsExpires;
        private BigDecimal revenusMensuels;
        private BigDecimal revenusTotal;
        private long paiementsRecus;
        private long paiementsEnAttente;
        private long paiementsEchoues;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class RevenusParMoisResponse {
        private String mois;
        private BigDecimal montant;
    }

    // Wrapper générique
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
        private int page;
        private int size;
        private long totalElements;
        private int totalPages;
        private boolean last;
    }
}
