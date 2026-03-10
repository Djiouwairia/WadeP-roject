package com.wade.sales.service;

import com.wade.sales.dto.SalesDtos.*;
import com.wade.sales.entity.*;
import com.wade.sales.repository.VenteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.*;
import java.time.format.TextStyle;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SalesService {

    private final VenteRepository venteRepo;
    private final ProductServiceClient productClient;

    // ─────────────────────────────────────────────
    //  CRÉER UNE VENTE
    // ─────────────────────────────────────────────

    public VenteResponse creerVente(CreateVenteRequest req) {
        // Calculer les totaux
        List<VenteItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (VenteItemRequest itemReq : req.getItems()) {
            BigDecimal sousTotal = itemReq.getPrixUnitaire()
                    .multiply(BigDecimal.valueOf(itemReq.getQuantite()));
            total = total.add(sousTotal);

            items.add(VenteItem.builder()
                    .produitId(itemReq.getProduitId())
                    .produitNom(itemReq.getProduitNom())
                    .quantite(itemReq.getQuantite())
                    .prixUnitaire(itemReq.getPrixUnitaire())
                    .sousTotal(sousTotal)
                    .build());
        }

        BigDecimal remise = req.getRemise() != null ? req.getRemise() : BigDecimal.ZERO;
        BigDecimal totalNet = total.subtract(remise);

        BigDecimal monnaieRendue = null;
        if (req.getMontantRecu() != null && "ESPECES".equals(req.getMethodePaiement())) {
            monnaieRendue = req.getMontantRecu().subtract(totalNet).max(BigDecimal.ZERO);
        }

        Vente vente = Vente.builder()
                .boutiqueId(req.getBoutiqueId())
                .gestionnaireId(req.getGestionnaireId())
                .gestionnaireNom(req.getGestionnaireNom())
                .total(total)
                .remise(remise)
                .totalNet(totalNet)
                .methodePaiement(MethodePaiementVente.valueOf(req.getMethodePaiement()))
                .montantRecu(req.getMontantRecu())
                .monnaieRendue(monnaieRendue)
                .statut(StatutVente.VALIDE)
                .build();

        vente = venteRepo.save(vente);

        // Lier les items à la vente
        for (VenteItem item : items) {
            item.setVente(vente);
        }
        vente.getItems().addAll(items);
        vente = venteRepo.save(vente);

        // ─── Déduire le stock via wade-product-service ───
        final Long venteId = vente.getId();
        for (VenteItemRequest itemReq : req.getItems()) {
            try {
                Map<String, Object> mouvementReq = Map.of(
                        "produitId", itemReq.getProduitId(),
                        "boutiqueId", req.getBoutiqueId(),
                        "type", "SORTIE_VENTE",
                        "quantite", itemReq.getQuantite(),
                        "motif", "Vente #" + venteId,
                        "referenceVente", venteId,
                        "userId", req.getGestionnaireId()
                );
                productClient.enregistrerMouvement(mouvementReq);
            } catch (Exception e) {
                // Non bloquant : la vente est enregistrée même si le stock échoue
                log.error("Échec déduction stock produit #{}: {}", itemReq.getProduitId(), e.getMessage());
            }
        }

        log.info("Vente #{} créée : {} FCFA (boutique #{})", vente.getId(), totalNet, req.getBoutiqueId());
        return toResponse(vente);
    }

    // ─────────────────────────────────────────────
    //  ANNULER UNE VENTE
    // ─────────────────────────────────────────────

    public VenteResponse annulerVente(Long id, AnnulerVenteRequest req) {
        Vente vente = findById(id);
        if (vente.getStatut() == StatutVente.ANNULE) {
            throw new RuntimeException("Cette vente est déjà annulée");
        }

        vente.setStatut(StatutVente.ANNULE);
        vente.setMotifAnnulation(req.getMotif());
        vente = venteRepo.save(vente);

        // Restituer le stock
        for (VenteItem item : vente.getItems()) {
            try {
                productClient.enregistrerMouvement(Map.of(
                        "produitId", item.getProduitId(),
                        "boutiqueId", vente.getBoutiqueId(),
                        "type", "RETOUR",
                        "quantite", item.getQuantite(),
                        "motif", "Annulation vente #" + id,
                        "referenceVente", id
                ));
            } catch (Exception e) {
                log.error("Échec restitution stock produit #{}: {}", item.getProduitId(), e.getMessage());
            }
        }

        log.info("Vente #{} annulée : {}", id, req.getMotif());
        return toResponse(vente);
    }

    // ─────────────────────────────────────────────
    //  LISTE & DÉTAIL
    // ─────────────────────────────────────────────

    @Transactional(readOnly = true)
    public PageResponse<VenteResponse> listerVentes(
            Long boutiqueId, Long gestionnaireId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Vente> result = gestionnaireId != null
                ? venteRepo.findByBoutiqueIdAndGestionnaireIdOrderByCreatedAtDesc(
                        boutiqueId, gestionnaireId, pageable)
                : venteRepo.findByBoutiqueIdOrderByCreatedAtDesc(boutiqueId, pageable);

        return PageResponse.<VenteResponse>builder()
                .content(result.getContent().stream().map(this::toResponse).toList())
                .page(result.getNumber()).size(result.getSize())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages()).last(result.isLast())
                .build();
    }

    @Transactional(readOnly = true)
    public VenteResponse getVenteById(Long id) {
        return toResponse(findById(id));
    }

    // ─────────────────────────────────────────────
    //  RAPPORTS
    // ─────────────────────────────────────────────

    @Transactional(readOnly = true)
    public DashboardOwnerResponse getDashboardOwner(Long boutiqueId) {
        LocalDateTime debutJour = LocalDate.now().atStartOfDay();
        LocalDateTime finJour   = LocalDate.now().atTime(LocalTime.MAX);
        LocalDateTime hier      = debutJour.minusDays(1);
        LocalDateTime debutSemaine = debutJour.minusDays(6);
        LocalDateTime debutMois = debutJour.withDayOfMonth(1);

        List<Object[]> ventesJours = venteRepo.ventesParJour(boutiqueId, debutSemaine);
        List<VenteParJour> ventesHebdo = ventesJours.stream().map(r -> {
            LocalDate date = ((java.sql.Date) r[0]).toLocalDate();
            return VenteParJour.builder()
                    .jour(date.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.FRENCH))
                    .montant((BigDecimal) r[1])
                    .build();
        }).toList();

        List<Object[]> top = venteRepo.topProduits(boutiqueId, debutSemaine, 5);
        List<TopProduit> topProduits = top.stream().map(r -> TopProduit.builder()
                .produitId(((Number) r[0]).longValue())
                .nom((String) r[1])
                .qteTotale(((Number) r[2]).longValue())
                .caTotale((BigDecimal) r[3])
                .build()).toList();

        return DashboardOwnerResponse.builder()
                .ventesAujourdhui(venteRepo.sumVentesPeriode(boutiqueId, debutJour, finJour))
                .nombreVentesAujourdhui(venteRepo.countVentesPeriode(boutiqueId, debutJour, finJour))
                .ventesHier(venteRepo.sumVentesPeriode(boutiqueId, hier, debutJour))
                .ventesSemaine(venteRepo.sumVentesPeriode(boutiqueId, debutSemaine, finJour))
                .ventesMois(venteRepo.sumVentesPeriode(boutiqueId, debutMois, finJour))
                .ventesHebdo(ventesHebdo)
                .topProduits(topProduits)
                .build();
    }

    @Transactional(readOnly = true)
    public RapportJournalierResponse getRapportJournalier(Long boutiqueId, LocalDate date) {
        LocalDateTime debut = date.atStartOfDay();
        LocalDateTime fin   = date.atTime(LocalTime.MAX);

        BigDecimal ca = venteRepo.sumVentesPeriode(boutiqueId, debut, fin);
        long count    = venteRepo.countVentesPeriode(boutiqueId, debut, fin);

        List<VenteResponse> dernieres = venteRepo
                .findByBoutiqueIdOrderByCreatedAtDesc(boutiqueId,
                        PageRequest.of(0, 10))
                .getContent().stream().map(this::toResponse).toList();

        return RapportJournalierResponse.builder()
                .date(date)
                .nombreVentes(count)
                .chiffreAffaires(ca != null ? ca : BigDecimal.ZERO)
                .dernieresVentes(dernieres)
                .build();
    }

    // ─────────────────────────────────────────────
    //  HELPERS
    // ─────────────────────────────────────────────

    private Vente findById(Long id) {
        return venteRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Vente #" + id + " introuvable"));
    }

    private VenteResponse toResponse(Vente v) {
        List<VenteItemResponse> itemsResp = v.getItems().stream()
                .map(i -> VenteItemResponse.builder()
                        .id(i.getId()).produitId(i.getProduitId())
                        .produitNom(i.getProduitNom()).quantite(i.getQuantite())
                        .prixUnitaire(i.getPrixUnitaire()).sousTotal(i.getSousTotal())
                        .build())
                .toList();

        return VenteResponse.builder()
                .id(v.getId()).boutiqueId(v.getBoutiqueId())
                .gestionnaireId(v.getGestionnaireId())
                .gestionnaireNom(v.getGestionnaireNom())
                .items(itemsResp)
                .total(v.getTotal()).remise(v.getRemise()).totalNet(v.getTotalNet())
                .methodePaiement(v.getMethodePaiement().name())
                .montantRecu(v.getMontantRecu()).monnaieRendue(v.getMonnaieRendue())
                .statut(v.getStatut().name())
                .motifAnnulation(v.getMotifAnnulation())
                .createdAt(v.getCreatedAt())
                .build();
    }
}
