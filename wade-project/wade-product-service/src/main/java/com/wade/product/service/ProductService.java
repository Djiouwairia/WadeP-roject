package com.wade.product.service;

import com.wade.product.dto.ProductDtos.*;
import com.wade.product.entity.*;
import com.wade.product.repository.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final ProduitRepository produitRepo;
    private final CategorieRepository categorieRepo;
    private final StockRepository stockRepo;
    private final MouvementStockRepository mouvementRepo;

    // ─────────────────────────────────────────────
    // CATÉGORIES
    // ─────────────────────────────────────────────

    public CategorieResponse creerCategorie(CreateCategorieRequest req) {
        if (categorieRepo.existsByNomIgnoreCaseAndBoutiqueId(req.getNom(), req.getBoutiqueId())) {
            throw new RuntimeException("Catégorie '" + req.getNom() + "' existe déjà");
        }
        Categorie cat = Categorie.builder()
                .nom(req.getNom())
                .boutiqueId(req.getBoutiqueId())
                .description(req.getDescription())
                .build();
        return toCategorieResponse(categorieRepo.save(cat));
    }

    @Transactional(readOnly = true)
    public List<CategorieResponse> getCategories(Long boutiqueId) {
        return categorieRepo.findByBoutiqueId(boutiqueId)
                .stream().map(this::toCategorieResponse).toList();
    }

    public void supprimerCategorie(Long id) {
        categorieRepo.deleteById(id);
    }

    // ─────────────────────────────────────────────
    // PRODUITS
    // ─────────────────────────────────────────────

    public ProduitResponse creerProduit(CreateProduitRequest req) {
        Categorie categorie = req.getCategorieId() != null
                ? categorieRepo.findById(req.getCategorieId()).orElse(null)
                : null;

        Produit produit = Produit.builder()
                .nom(req.getNom())
                .boutiqueId(req.getBoutiqueId())
                .categorie(categorie)
                .prixAchat(req.getPrixAchat())
                .prixVente(req.getPrixVente())
                .description(req.getDescription())
                .imageUrl(req.getImageUrl())
                .codeBarre(req.getCodeBarre())
                .actif(true)
                .build();
        produit = produitRepo.save(produit);

        // Créer le stock initial
        Stock stock = Stock.builder()
                .produit(produit)
                .quantite(req.getQuantiteInitiale())
                .quantiteMinAlerte(req.getQuantiteMinAlerte() > 0 ? req.getQuantiteMinAlerte() : 5)
                .derniereMiseAJour(LocalDateTime.now())
                .build();
        stockRepo.save(stock);

        // Enregistrer mouvement si quantité initiale > 0
        if (req.getQuantiteInitiale() > 0) {
            enregistrerMouvement(produit.getId(), req.getBoutiqueId(),
                    MouvementType.ENTREE, req.getQuantiteInitiale(),
                    0, req.getQuantiteInitiale(), "Stock initial", null, null);
        }

        log.info("Produit créé : {} (boutique #{})", produit.getNom(), produit.getBoutiqueId());
        return toProduitResponse(produit, stock);
    }

    @Transactional(readOnly = true)
    public PageResponse<ProduitResponse> listerProduits(
            Long boutiqueId, Long categorieId, String search, int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("nom").ascending());
        Page<Produit> result;

        if (search != null && !search.isBlank()) {
            result = produitRepo.searchProduits(boutiqueId, search, pageable);
        } else if (categorieId != null) {
            result = produitRepo.findByBoutiqueIdAndCategorieIdAndActifTrue(boutiqueId, categorieId, pageable);
        } else {
            result = produitRepo.findByBoutiqueIdAndActifTrue(boutiqueId, pageable);
        }

        return buildPage(result);
    }

    @Transactional(readOnly = true)
    public ProduitResponse getProduitById(Long id) {
        Produit p = produitRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit #" + id + " introuvable"));
        Stock s = stockRepo.findByProduitId(id).orElse(new Stock());
        return toProduitResponse(p, s);
    }

    public ProduitResponse modifierProduit(Long id, UpdateProduitRequest req) {
        Produit p = produitRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit introuvable"));
        if (req.getNom() != null)
            p.setNom(req.getNom());
        if (req.getPrixAchat() != null)
            p.setPrixAchat(req.getPrixAchat());
        if (req.getPrixVente() != null)
            p.setPrixVente(req.getPrixVente());
        if (req.getDescription() != null)
            p.setDescription(req.getDescription());
        if (req.getImageUrl() != null)
            p.setImageUrl(req.getImageUrl());
        if (req.getCodeBarre() != null)
            p.setCodeBarre(req.getCodeBarre());
        if (req.getCategorieId() != null) {
            categorieRepo.findById(req.getCategorieId()).ifPresent(p::setCategorie);
        }
        p = produitRepo.save(p);
        Stock s = stockRepo.findByProduitId(id).orElse(new Stock());
        return toProduitResponse(p, s);
    }

    public void archiverProduit(Long id) {
        Produit p = produitRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit introuvable"));
        p.setActif(false);
        produitRepo.save(p);
    }

    // ─────────────────────────────────────────────
    // STOCK
    // ─────────────────────────────────────────────

    public MouvementResponse mouvementStock(MouvementStockRequest req) {
        Stock stock = stockRepo.findByProduitId(req.getProduitId())
                .orElseThrow(() -> new RuntimeException("Stock introuvable"));

        int avant = stock.getQuantite();
        int apres;

        switch (req.getType()) {
            case ENTREE, RETOUR -> apres = avant + req.getQuantite();
            case SORTIE_VENTE, AJUSTEMENT -> {
                if (avant < req.getQuantite()) {
                    throw new RuntimeException("Stock insuffisant : disponible=" + avant +
                            ", demandé=" + req.getQuantite());
                }
                apres = req.getType() == MouvementType.SORTIE_VENTE
                        ? avant - req.getQuantite()
                        : avant - req.getQuantite();
            }
            case INVENTAIRE -> apres = req.getQuantite(); // remplace le stock
            default -> throw new RuntimeException("Type de mouvement inconnu");
        }

        stock.setQuantite(apres);
        stock.setDerniereMiseAJour(LocalDateTime.now());
        stockRepo.save(stock);

        MouvementStock mouvement = enregistrerMouvement(
                req.getProduitId(), req.getBoutiqueId(),
                req.getType(), req.getQuantite(),
                avant, apres, req.getMotif(),
                req.getReferenceVente(), req.getUserId());

        Produit p = produitRepo.findById(req.getProduitId()).orElse(null);
        return toMouvementResponse(mouvement, p != null ? p.getNom() : "");
    }

    public void ajustementInventaire(AjustementStockRequest req) {
        for (AjustementItem item : req.getItems()) {
            Stock stock = stockRepo.findByProduitId(item.getProduitId())
                    .orElseThrow(() -> new RuntimeException("Stock introuvable pour produit #" + item.getProduitId()));
            int avant = stock.getQuantite();
            stock.setQuantite(item.getNouvelleQuantite());
            stock.setDerniereMiseAJour(LocalDateTime.now());
            stockRepo.save(stock);

            enregistrerMouvement(item.getProduitId(), req.getBoutiqueId(),
                    MouvementType.INVENTAIRE, item.getNouvelleQuantite(),
                    avant, item.getNouvelleQuantite(),
                    item.getMotif() != null ? item.getMotif() : "Inventaire",
                    null, req.getUserId());
        }
        log.info("Inventaire effectué pour boutique #{} : {} produits ajustés",
                req.getBoutiqueId(), req.getItems().size());
    }

    @Transactional(readOnly = true)
    public StockDashboardResponse getStockDashboard(Long boutiqueId) {
        List<Stock> alertes = stockRepo.findProduitsEnAlerte(boutiqueId);
        List<Stock> ruptures = stockRepo.findProduitsEnRupture(boutiqueId);

        return StockDashboardResponse.builder()
                .totalProduits(produitRepo.countByBoutiqueIdAndActifTrue(boutiqueId))
                .produitsActifs(produitRepo.countByBoutiqueIdAndActifTrue(boutiqueId))
                .produitsEnAlerte(alertes.size())
                .produitsEnRupture(ruptures.size())
                .alertes(alertes.stream()
                        .map(s -> toProduitResponse(s.getProduit(), s))
                        .toList())
                .build();
    }

    @Transactional(readOnly = true)
    public PageResponse<MouvementResponse> getMouvements(
            Long boutiqueId, Long produitId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<MouvementStock> result = produitId != null
                ? mouvementRepo.findByProduitIdOrderByCreatedAtDesc(produitId, pageable)
                : mouvementRepo.findByBoutiqueIdOrderByCreatedAtDesc(boutiqueId, pageable);

        return PageResponse.<MouvementResponse>builder()
                .content(result.getContent().stream().map(m -> {
                    Produit p = produitRepo.findById(m.getProduitId()).orElse(null);
                    return toMouvementResponse(m, p != null ? p.getNom() : "");
                }).toList())
                .page(result.getNumber()).size(result.getSize())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages()).last(result.isLast())
                .build();
    }

    // ─────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────

    private MouvementStock enregistrerMouvement(Long produitId, Long boutiqueId,
            MouvementType type, int quantite, int avant, int apres,
            String motif, Long referenceVente, Long userId) {
        return mouvementRepo.save(MouvementStock.builder()
                .produitId(produitId).boutiqueId(boutiqueId)
                .type(type).quantite(quantite)
                .quantiteAvant(avant).quantiteApres(apres)
                .motif(motif).referenceVente(referenceVente).userId(userId)
                .build());
    }

    private ProduitResponse toProduitResponse(Produit p, Stock s) {
        BigDecimal marge = null;
        if (p.getPrixAchat() != null && p.getPrixAchat().compareTo(BigDecimal.ZERO) > 0) {
            marge = p.getPrixVente().subtract(p.getPrixAchat())
                    .divide(p.getPrixAchat(), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        }
        int qty = s.getQuantite();
        int alerte = s.getQuantiteMinAlerte();

        return ProduitResponse.builder()
                .id(p.getId()).nom(p.getNom())
                .categorie(p.getCategorie() != null ? toCategorieResponse(p.getCategorie()) : null)
                .boutiqueId(p.getBoutiqueId())
                .prixAchat(p.getPrixAchat()).prixVente(p.getPrixVente())
                .margePercent(marge)
                .description(p.getDescription()).imageUrl(p.getImageUrl())
                .codeBarre(p.getCodeBarre()).actif(p.isActif())
                .stock(StockInfo.builder()
                        .id(s.getId()).quantite(qty)
                        .quantiteMinAlerte(alerte)
                        .enAlerte(qty <= alerte && qty > 0)
                        .enRupture(qty == 0)
                        .derniereMiseAJour(s.getDerniereMiseAJour())
                        .build())
                .createdAt(p.getCreatedAt()).updatedAt(p.getUpdatedAt())
                .build();
    }

    private CategorieResponse toCategorieResponse(Categorie c) {
        return CategorieResponse.builder()
                .id(c.getId()).nom(c.getNom())
                .boutiqueId(c.getBoutiqueId())
                .description(c.getDescription())
                .createdAt(c.getCreatedAt())
                .build();
    }

    private MouvementResponse toMouvementResponse(MouvementStock m, String produitNom) {
        return MouvementResponse.builder()
                .id(m.getId()).produitId(m.getProduitId())
                .produitNom(produitNom).boutiqueId(m.getBoutiqueId())
                .type(m.getType()).quantite(m.getQuantite())
                .quantiteAvant(m.getQuantiteAvant()).quantiteApres(m.getQuantiteApres())
                .motif(m.getMotif()).referenceVente(m.getReferenceVente())
                .createdAt(m.getCreatedAt())
                .build();
    }

    private PageResponse<ProduitResponse> buildPage(Page<Produit> page) {
        return PageResponse.<ProduitResponse>builder()
                .content(page.getContent().stream().map(p -> {
                    Stock s = stockRepo.findByProduitId(p.getId()).orElse(new Stock());
                    return toProduitResponse(p, s);
                }).toList())
                .page(page.getNumber()).size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages()).last(page.isLast())
                .build();
    }
}
