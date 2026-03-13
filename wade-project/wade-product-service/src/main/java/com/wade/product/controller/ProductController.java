package com.wade.product.controller;

import com.wade.product.dto.ProductDtos.*;
import com.wade.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // ─── PRODUITS ────────────────────────────────────────────────
    @Tag(name = "Produits")
    @RestController
    @RequestMapping("/api/produits")
    public class ProduitApi {

        @PostMapping
        @Operation(summary = "Créer un produit")
        public ResponseEntity<ApiResponse<ProduitResponse>> creer(
                @Valid @RequestBody CreateProduitRequest req) {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.ok("Produit créé", productService.creerProduit(req)));
        }

        @GetMapping
        @Operation(summary = "Lister les produits d'une boutique")
        public ResponseEntity<ApiResponse<PageResponse<ProduitResponse>>> lister(
                @RequestParam Long boutiqueId,
                @RequestParam(required = false) Long categorieId,
                @RequestParam(required = false) String search,
                @RequestParam(defaultValue = "0") int page,
                @RequestParam(defaultValue = "20") int size) {
            return ResponseEntity.ok(ApiResponse.ok(
                    productService.listerProduits(boutiqueId, categorieId, search, page, size)));
        }

        @GetMapping("/{id}")
        @Operation(summary = "Détail d'un produit")
        public ResponseEntity<ApiResponse<ProduitResponse>> getById(@PathVariable Long id) {
            return ResponseEntity.ok(ApiResponse.ok(productService.getProduitById(id)));
        }

        @PutMapping("/{id}")
        @Operation(summary = "Modifier un produit")
        public ResponseEntity<ApiResponse<ProduitResponse>> modifier(
                @PathVariable Long id,
                @RequestBody UpdateProduitRequest req) {
            return ResponseEntity.ok(ApiResponse.ok("Produit mis à jour",
                    productService.modifierProduit(id, req)));
        }

        @DeleteMapping("/{id}")
        @Operation(summary = "Archiver un produit")
        public ResponseEntity<ApiResponse<Void>> archiver(@PathVariable Long id) {
            productService.archiverProduit(id);
            return ResponseEntity.ok(ApiResponse.ok("Produit archivé", null));
        }
    }

    // ─── CATÉGORIES ──────────────────────────────────────────────
    @Tag(name = "Catégories")
    @RestController
    @RequestMapping("/api/categories")
    public class CategorieApi {

        @PostMapping
        @Operation(summary = "Créer une catégorie")
        public ResponseEntity<ApiResponse<CategorieResponse>> creer(
                @Valid @RequestBody CreateCategorieRequest req) {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.ok("Catégorie créée", productService.creerCategorie(req)));
        }

        @GetMapping
        @Operation(summary = "Lister les catégories d'une boutique")
        public ResponseEntity<ApiResponse<List<CategorieResponse>>> lister(
                @RequestParam Long boutiqueId) {
            return ResponseEntity.ok(ApiResponse.ok(productService.getCategories(boutiqueId)));
        }

        @DeleteMapping("/{id}")
        @Operation(summary = "Supprimer une catégorie")
        public ResponseEntity<ApiResponse<Void>> supprimer(@PathVariable Long id) {
            productService.supprimerCategorie(id);
            return ResponseEntity.ok(ApiResponse.ok("Catégorie supprimée", null));
        }
    }

    // ─── STOCK ───────────────────────────────────────────────────
    @Tag(name = "Stock")
    @RestController
    @RequestMapping("/api/stock")
    public class StockApi {

        @PostMapping("/mouvement")
        @Operation(summary = "Enregistrer un mouvement de stock")
        public ResponseEntity<ApiResponse<MouvementResponse>> mouvement(
                @Valid @RequestBody MouvementStockRequest req) {
            return ResponseEntity.ok(ApiResponse.ok("Mouvement enregistré",
                    productService.mouvementStock(req)));
        }

        @PostMapping("/inventaire")
        @Operation(summary = "Ajustement inventaire en masse")
        public ResponseEntity<ApiResponse<Void>> inventaire(
                @Valid @RequestBody AjustementStockRequest req) {
            productService.ajustementInventaire(req);
            return ResponseEntity.ok(ApiResponse.ok("Inventaire sauvegardé", null));
        }

        @GetMapping("/dashboard")
        @Operation(summary = "Dashboard stock d'une boutique")
        public ResponseEntity<ApiResponse<StockDashboardResponse>> dashboard(
                @RequestParam Long boutiqueId) {
            return ResponseEntity.ok(ApiResponse.ok(productService.getStockDashboard(boutiqueId)));
        }

        @GetMapping("/mouvements")
        @Operation(summary = "Historique des mouvements")
        public ResponseEntity<ApiResponse<PageResponse<MouvementResponse>>> mouvements(
                @RequestParam Long boutiqueId,
                @RequestParam(required = false) Long produitId,
                @RequestParam(defaultValue = "0") int page,
                @RequestParam(defaultValue = "20") int size) {
            return ResponseEntity.ok(ApiResponse.ok(
                    productService.getMouvements(boutiqueId, produitId, page, size)));
        }
    }
}
