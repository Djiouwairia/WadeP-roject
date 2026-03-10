package com.wade.sales.service;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Client Feign pour appeler wade-product-service
 * Utilisé après chaque vente pour déduire le stock automatiquement.
 */
@FeignClient(name = "wade-product-service", fallback = ProductServiceClient.Fallback.class)
public interface ProductServiceClient {

    @PostMapping("/api/stock/mouvement")
    Map<String, Object> enregistrerMouvement(@RequestBody Map<String, Object> request);

    @GetMapping("/api/produits/{id}")
    Map<String, Object> getProduit(@PathVariable Long id);

    /**
     * Fallback en cas d'indisponibilité du product-service.
     * La vente est enregistrée mais le mouvement de stock sera à synchroniser manuellement.
     */
    class Fallback implements ProductServiceClient {
        @Override
        public Map<String, Object> enregistrerMouvement(Map<String, Object> request) {
            // Log l'échec pour traitement ultérieur
            System.err.println("[FALLBACK] Mouvement stock non enregistré pour produit: " +
                    request.get("produitId"));
            return Map.of("success", false, "message", "Service stock indisponible");
        }

        @Override
        public Map<String, Object> getProduit(Long id) {
            return Map.of("success", false);
        }
    }
}
