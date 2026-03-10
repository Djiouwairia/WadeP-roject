package com.wade.boutique.controller;

import com.wade.boutique.dto.BoutiqueDtos.*;
import com.wade.boutique.enums.*;
import com.wade.boutique.service.BoutiqueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class BoutiqueController {

    private final BoutiqueService boutiqueService;

    // ─── BOUTIQUES ───────────────────────────────────────────────
    @Tag(name = "Boutiques")
    @RestController
    @RequestMapping("/api/boutiques")
    @RequiredArgsConstructor
    class BoutiqueApi {

        @PostMapping
        @Operation(summary = "Créer une boutique")
        public ResponseEntity<ApiResponse<BoutiqueResponse>> creer(
                @Valid @RequestBody CreateBoutiqueRequest req) {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.ok("Boutique créée", boutiqueService.creerBoutique(req)));
        }

        @GetMapping
        @Operation(summary = "Lister toutes les boutiques")
        public ResponseEntity<ApiResponse<PageResponse<BoutiqueResponse>>> lister(
                @RequestParam(required = false) StatutBoutique statut,
                @RequestParam(required = false) String ville,
                @RequestParam(required = false) String search,
                @RequestParam(defaultValue = "0") int page,
                @RequestParam(defaultValue = "10") int size) {
            return ResponseEntity.ok(ApiResponse.ok(
                    boutiqueService.listerBoutiques(statut, ville, search, page, size)));
        }

        @GetMapping("/{id}")
        @Operation(summary = "Détail d'une boutique")
        public ResponseEntity<ApiResponse<BoutiqueResponse>> getById(@PathVariable Long id) {
            return ResponseEntity.ok(ApiResponse.ok(boutiqueService.getBoutiqueById(id)));
        }

        @GetMapping("/proprietaire/{proprietaireId}")
        @Operation(summary = "Boutique du propriétaire connecté")
        public ResponseEntity<ApiResponse<BoutiqueResponse>> getByProprietaire(
                @PathVariable Long proprietaireId) {
            return ResponseEntity.ok(ApiResponse.ok(
                    boutiqueService.getBoutiqueByProprietaire(proprietaireId)));
        }

        @PutMapping("/{id}")
        @Operation(summary = "Modifier une boutique")
        public ResponseEntity<ApiResponse<BoutiqueResponse>> modifier(
                @PathVariable Long id,
                @RequestBody UpdateBoutiqueRequest req) {
            return ResponseEntity.ok(ApiResponse.ok("Boutique mise à jour",
                    boutiqueService.modifierBoutique(id, req)));
        }

        @PatchMapping("/{id}/statut")
        @Operation(summary = "Changer le statut d'une boutique")
        public ResponseEntity<ApiResponse<BoutiqueResponse>> changerStatut(
                @PathVariable Long id,
                @RequestBody ChangerStatutRequest req) {
            return ResponseEntity.ok(ApiResponse.ok("Statut mis à jour",
                    boutiqueService.changerStatut(id, req)));
        }

        @DeleteMapping("/{id}")
        @Operation(summary = "Supprimer une boutique")
        public ResponseEntity<ApiResponse<Void>> supprimer(@PathVariable Long id) {
            boutiqueService.supprimerBoutique(id);
            return ResponseEntity.ok(ApiResponse.ok("Boutique supprimée", null));
        }

        @GetMapping("/admin/dashboard")
        @Operation(summary = "Dashboard statistiques admin")
        public ResponseEntity<ApiResponse<DashboardAdminResponse>> dashboard() {
            return ResponseEntity.ok(ApiResponse.ok(boutiqueService.getDashboardAdmin()));
        }

        @GetMapping("/admin/revenus-par-mois")
        @Operation(summary = "Revenus par mois")
        public ResponseEntity<ApiResponse<List<RevenusParMoisResponse>>> revenusParMois(
                @RequestParam(defaultValue = "2025") int annee) {
            return ResponseEntity.ok(ApiResponse.ok(boutiqueService.getRevenusParMois(annee)));
        }
    }

    // ─── PLANS ───────────────────────────────────────────────────
    @Tag(name = "Plans d'abonnement")
    @RestController
    @RequestMapping("/api/plans")
    @RequiredArgsConstructor
    class PlanApi {

        @GetMapping
        @Operation(summary = "Lister les plans actifs")
        public ResponseEntity<ApiResponse<List<PlanResponse>>> lister() {
            return ResponseEntity.ok(ApiResponse.ok(boutiqueService.listerPlans()));
        }

        @PostMapping
        @Operation(summary = "Créer un plan")
        public ResponseEntity<ApiResponse<PlanResponse>> creer(
                @Valid @RequestBody CreatePlanRequest req) {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.ok("Plan créé", boutiqueService.creerPlan(req)));
        }

        @PutMapping("/{id}")
        @Operation(summary = "Modifier un plan")
        public ResponseEntity<ApiResponse<PlanResponse>> modifier(
                @PathVariable Long id,
                @RequestBody CreatePlanRequest req) {
            return ResponseEntity.ok(ApiResponse.ok("Plan modifié",
                    boutiqueService.modifierPlan(id, req)));
        }
    }

    // ─── ABONNEMENTS ──────────────────────────────────────────────
    @Tag(name = "Abonnements")
    @RestController
    @RequestMapping("/api/abonnements")
    @RequiredArgsConstructor
    class AbonnementApi {

        @PostMapping
        @Operation(summary = "Créer un abonnement")
        public ResponseEntity<ApiResponse<AbonnementResponse>> creer(
                @Valid @RequestBody CreateAbonnementRequest req) {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.ok("Abonnement créé", boutiqueService.creerAbonnement(req)));
        }

        @PatchMapping("/{id}/renouveler")
        @Operation(summary = "Renouveler un abonnement")
        public ResponseEntity<ApiResponse<AbonnementResponse>> renouveler(
                @PathVariable Long id) {
            return ResponseEntity.ok(ApiResponse.ok("Abonnement renouvelé",
                    boutiqueService.renouvelerAbonnement(id)));
        }
    }

    // ─── PAIEMENTS ────────────────────────────────────────────────
    @Tag(name = "Paiements")
    @RestController
    @RequestMapping("/api/paiements")
    @RequiredArgsConstructor
    class PaiementApi {

        @PostMapping
        @Operation(summary = "Enregistrer un paiement")
        public ResponseEntity<ApiResponse<PaiementResponse>> enregistrer(
                @Valid @RequestBody CreatePaiementRequest req) {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.ok("Paiement enregistré",
                            boutiqueService.enregistrerPaiement(req)));
        }

        @GetMapping
        @Operation(summary = "Lister les paiements")
        public ResponseEntity<ApiResponse<PageResponse<PaiementResponse>>> lister(
                @RequestParam(required = false) StatutPaiement statut,
                @RequestParam(defaultValue = "0") int page,
                @RequestParam(defaultValue = "10") int size) {
            return ResponseEntity.ok(ApiResponse.ok(
                    boutiqueService.listerPaiements(statut, page, size)));
        }
    }
}
