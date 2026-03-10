package com.wade.sales.controller;

import com.wade.sales.dto.SalesDtos.*;
import com.wade.sales.service.SalesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
@Tag(name = "Ventes & POS")
public class SalesController {

    private final SalesService salesService;

    // ─── VENTES ──────────────────────────────────────────────────
    @PostMapping("/api/ventes")
    @Operation(summary = "Créer une vente (POS)")
    public ResponseEntity<ApiResponse<VenteResponse>> creerVente(
            @Valid @RequestBody CreateVenteRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Vente enregistrée", salesService.creerVente(req)));
    }

    @GetMapping("/api/ventes")
    @Operation(summary = "Historique des ventes d'une boutique")
    public ResponseEntity<ApiResponse<PageResponse<VenteResponse>>> lister(
            @RequestParam Long boutiqueId,
            @RequestParam(required = false) Long gestionnaireId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                salesService.listerVentes(boutiqueId, gestionnaireId, page, size)));
    }

    @GetMapping("/api/ventes/{id}")
    @Operation(summary = "Détail d'une vente / ticket")
    public ResponseEntity<ApiResponse<VenteResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(salesService.getVenteById(id)));
    }

    @PatchMapping("/api/ventes/{id}/annuler")
    @Operation(summary = "Annuler une vente")
    public ResponseEntity<ApiResponse<VenteResponse>> annuler(
            @PathVariable Long id,
            @RequestBody AnnulerVenteRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Vente annulée", salesService.annulerVente(id, req)));
    }

    // ─── RAPPORTS ────────────────────────────────────────────────
    @GetMapping("/api/rapports/dashboard")
    @Operation(summary = "Dashboard propriétaire — KPIs + graphiques")
    public ResponseEntity<ApiResponse<DashboardOwnerResponse>> dashboard(
            @RequestParam Long boutiqueId) {
        return ResponseEntity.ok(ApiResponse.ok(salesService.getDashboardOwner(boutiqueId)));
    }

    @GetMapping("/api/rapports/journalier")
    @Operation(summary = "Rapport journalier")
    public ResponseEntity<ApiResponse<RapportJournalierResponse>> journalier(
            @RequestParam Long boutiqueId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date == null) date = LocalDate.now();
        return ResponseEntity.ok(ApiResponse.ok(salesService.getRapportJournalier(boutiqueId, date)));
    }
}
