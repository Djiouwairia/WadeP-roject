package com.wade.boutique.service;

import com.wade.boutique.dto.BoutiqueDtos.*;
import com.wade.boutique.entity.*;
import com.wade.boutique.enums.*;
import com.wade.boutique.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BoutiqueService {

    private final BoutiqueRepository boutiqueRepo;
    private final AbonnementRepository abonnementRepo;
    private final PlanRepository planRepo;
    private final PaiementRepository paiementRepo;

    @Value("${wade.subscription.trial-days:14}")
    private int trialDays;

    // ─────────────────────────────────────────────
    //  BOUTIQUES
    // ─────────────────────────────────────────────

    public BoutiqueResponse creerBoutique(CreateBoutiqueRequest req) {
        Boutique boutique = Boutique.builder()
                .nom(req.getNom())
                .proprietaireNom(req.getProprietaireNom())
                .proprietaireId(req.getProprietaireId())
                .email(req.getEmail())
                .telephone(req.getTelephone())
                .adresse(req.getAdresse())
                .ville(req.getVille())
                .statut(StatutBoutique.ESSAI)
                .dateInscription(LocalDateTime.now())
                .build();
        boutique = boutiqueRepo.save(boutique);

        // Créer période d'essai automatiquement
        Plan planEssai = planRepo.findByActifTrue().stream()
                .min(Comparator.comparing(Plan::getPrixMensuel))
                .orElse(null);

        if (planEssai != null) {
            Abonnement essai = Abonnement.builder()
                    .boutique(boutique)
                    .plan(planEssai)
                    .dateDebut(LocalDate.now())
                    .dateFin(LocalDate.now().plusDays(trialDays))
                    .statut(StatutAbonnement.ESSAI)
                    .montant(BigDecimal.ZERO)
                    .essai(true)
                    .build();
            abonnementRepo.save(essai);
        }

        log.info("Boutique créée : {} (propriétaire: {})", boutique.getNom(), boutique.getProprietaireId());
        return toResponse(boutique);
    }

    @Transactional(readOnly = true)
    public PageResponse<BoutiqueResponse> listerBoutiques(
            StatutBoutique statut, String ville, String search, int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Boutique> result;

        if (search != null && !search.isBlank()) {
            result = boutiqueRepo.searchBoutiques(search, pageable);
        } else if (statut != null && ville != null && !ville.isBlank()) {
            result = boutiqueRepo.findByStatutAndVilleIgnoreCase(statut, ville, pageable);
        } else if (statut != null) {
            result = boutiqueRepo.findByStatut(statut, pageable);
        } else if (ville != null && !ville.isBlank()) {
            result = boutiqueRepo.findByVilleIgnoreCase(ville, pageable);
        } else {
            result = boutiqueRepo.findAll(pageable);
        }

        return PageResponse.<BoutiqueResponse>builder()
                .content(result.getContent().stream().map(this::toResponse).toList())
                .page(result.getNumber())
                .size(result.getSize())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .last(result.isLast())
                .build();
    }

    @Transactional(readOnly = true)
    public BoutiqueResponse getBoutiqueById(Long id) {
        return toResponse(findBoutiqueById(id));
    }

    @Transactional(readOnly = true)
    public BoutiqueResponse getBoutiqueByProprietaire(Long proprietaireId) {
        return toResponse(boutiqueRepo.findByProprietaireId(proprietaireId)
                .orElseThrow(() -> new RuntimeException("Boutique introuvable")));
    }

    public BoutiqueResponse modifierBoutique(Long id, UpdateBoutiqueRequest req) {
        Boutique boutique = findBoutiqueById(id);
        if (req.getNom() != null) boutique.setNom(req.getNom());
        if (req.getTelephone() != null) boutique.setTelephone(req.getTelephone());
        if (req.getAdresse() != null) boutique.setAdresse(req.getAdresse());
        if (req.getVille() != null) boutique.setVille(req.getVille());
        if (req.getEmail() != null) boutique.setEmail(req.getEmail());
        if (req.getLogoUrl() != null) boutique.setLogoUrl(req.getLogoUrl());
        return toResponse(boutiqueRepo.save(boutique));
    }

    public BoutiqueResponse changerStatut(Long id, ChangerStatutRequest req) {
        Boutique boutique = findBoutiqueById(id);
        boutique.setStatut(req.getStatut());
        log.info("Statut boutique #{} changé vers {}", id, req.getStatut());
        return toResponse(boutiqueRepo.save(boutique));
    }

    public void supprimerBoutique(Long id) {
        boutiqueRepo.delete(findBoutiqueById(id));
    }

    // ─────────────────────────────────────────────
    //  ABONNEMENTS
    // ─────────────────────────────────────────────

    public AbonnementResponse creerAbonnement(CreateAbonnementRequest req) {
        Boutique boutique = findBoutiqueById(req.getBoutiqueId());
        Plan plan = planRepo.findById(req.getPlanId())
                .orElseThrow(() -> new RuntimeException("Plan introuvable"));

        // Désactiver l'abonnement actuel
        abonnementRepo.findTopByBoutiqueOrderByCreatedAtDesc(boutique)
                .ifPresent(a -> { a.setStatut(StatutAbonnement.EXPIRE); abonnementRepo.save(a); });

        Abonnement abonnement = Abonnement.builder()
                .boutique(boutique)
                .plan(plan)
                .dateDebut(req.getDateDebut())
                .dateFin(req.getDateFin())
                .statut(StatutAbonnement.ACTIF)
                .montant(plan.getPrixMensuel())
                .essai(false)
                .build();
        abonnement = abonnementRepo.save(abonnement);

        // Activer la boutique
        boutique.setStatut(StatutBoutique.ACTIF);
        boutiqueRepo.save(boutique);

        // Créer le paiement correspondant
        Paiement paiement = Paiement.builder()
                .boutique(boutique)
                .abonnement(abonnement)
                .montant(plan.getPrixMensuel())
                .methode(req.getMethodePaiement())
                .statut(StatutPaiement.CONFIRME)
                .datePaiement(LocalDateTime.now())
                .build();
        paiementRepo.save(paiement);

        return toAbonnementResponse(abonnement);
    }

    public AbonnementResponse renouvelerAbonnement(Long id) {
        Abonnement ancien = abonnementRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Abonnement introuvable"));

        Abonnement nouveau = Abonnement.builder()
                .boutique(ancien.getBoutique())
                .plan(ancien.getPlan())
                .dateDebut(LocalDate.now())
                .dateFin(LocalDate.now().plusMonths(1))
                .statut(StatutAbonnement.ACTIF)
                .montant(ancien.getPlan().getPrixMensuel())
                .essai(false)
                .build();

        ancien.setStatut(StatutAbonnement.EXPIRE);
        abonnementRepo.save(ancien);
        nouveau = abonnementRepo.save(nouveau);

        ancien.getBoutique().setStatut(StatutBoutique.ACTIF);
        boutiqueRepo.save(ancien.getBoutique());

        return toAbonnementResponse(nouveau);
    }

    /** Job planifié — chaque nuit à minuit : suspension des abonnements expirés */
    @Scheduled(cron = "0 0 0 * * *")
    public void suspendreAbonnementsExpires() {
        LocalDate hier = LocalDate.now().minusDays(1);
        List<Abonnement> expires = abonnementRepo.findByStatutAndDateFinBefore(StatutAbonnement.ACTIF, hier);
        for (Abonnement a : expires) {
            a.setStatut(StatutAbonnement.EXPIRE);
            abonnementRepo.save(a);
            a.getBoutique().setStatut(StatutBoutique.SUSPENDU);
            boutiqueRepo.save(a.getBoutique());
            log.info("Boutique #{} suspendue (abonnement expiré)", a.getBoutique().getId());
        }
        if (!expires.isEmpty()) {
            log.info("{} boutique(s) suspendue(s) automatiquement", expires.size());
        }
    }

    // ─────────────────────────────────────────────
    //  PLANS
    // ─────────────────────────────────────────────

    public List<PlanResponse> listerPlans() {
        return planRepo.findByActifTrue().stream().map(this::toPlanResponse).toList();
    }

    public PlanResponse creerPlan(CreatePlanRequest req) {
        Plan plan = Plan.builder()
                .nom(req.getNom())
                .prixMensuel(req.getPrixMensuel())
                .maxPointsVente(req.getMaxPointsVente())
                .fonctionnalites(req.getFonctionnalites())
                .actif(true)
                .build();
        return toPlanResponse(planRepo.save(plan));
    }

    public PlanResponse modifierPlan(Long id, CreatePlanRequest req) {
        Plan plan = planRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Plan introuvable"));
        plan.setNom(req.getNom());
        plan.setPrixMensuel(req.getPrixMensuel());
        plan.setMaxPointsVente(req.getMaxPointsVente());
        plan.setFonctionnalites(req.getFonctionnalites());
        return toPlanResponse(planRepo.save(plan));
    }

    // ─────────────────────────────────────────────
    //  PAIEMENTS
    // ─────────────────────────────────────────────

    public PaiementResponse enregistrerPaiement(CreatePaiementRequest req) {
        Boutique boutique = findBoutiqueById(req.getBoutiqueId());
        Abonnement abonnement = req.getAbonnementId() != null
                ? abonnementRepo.findById(req.getAbonnementId()).orElse(null)
                : null;

        Paiement paiement = Paiement.builder()
                .boutique(boutique)
                .abonnement(abonnement)
                .montant(req.getMontant())
                .methode(req.getMethode())
                .statut(StatutPaiement.CONFIRME)
                .reference(req.getReference())
                .notes(req.getNotes())
                .datePaiement(LocalDateTime.now())
                .build();
        return toPaiementResponse(paiementRepo.save(paiement));
    }

    @Transactional(readOnly = true)
    public PageResponse<PaiementResponse> listerPaiements(StatutPaiement statut, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Paiement> result = statut != null
                ? paiementRepo.findByStatut(statut, pageable)
                : paiementRepo.findAll(pageable);
        return PageResponse.<PaiementResponse>builder()
                .content(result.getContent().stream().map(this::toPaiementResponse).toList())
                .page(result.getNumber()).size(result.getSize())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages()).last(result.isLast())
                .build();
    }

    // ─────────────────────────────────────────────
    //  DASHBOARD ADMIN
    // ─────────────────────────────────────────────

    @Transactional(readOnly = true)
    public DashboardAdminResponse getDashboardAdmin() {
        LocalDateTime debutMois = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LocalDateTime finMois = LocalDateTime.now();

        return DashboardAdminResponse.builder()
                .totalBoutiques(boutiqueRepo.count())
                .boutiquesActives(boutiqueRepo.countByStatut(StatutBoutique.ACTIF))
                .boutiquesSuspendues(boutiqueRepo.countByStatut(StatutBoutique.SUSPENDU))
                .abonnementsActifs(abonnementRepo.countByStatut(StatutAbonnement.ACTIF))
                .abonnementsEssai(abonnementRepo.countByStatut(StatutAbonnement.ESSAI))
                .abonnementsExpires(abonnementRepo.countByStatut(StatutAbonnement.EXPIRE))
                .revenusMensuels(paiementRepo.sumRevenusEntreDates(debutMois, finMois))
                .revenusTotal(paiementRepo.sumRevenusEntreDates(
                        LocalDateTime.of(2024, 1, 1, 0, 0), finMois))
                .paiementsRecus(paiementRepo.countByStatut(StatutPaiement.CONFIRME))
                .paiementsEnAttente(paiementRepo.countByStatut(StatutPaiement.EN_ATTENTE))
                .paiementsEchoues(paiementRepo.countByStatut(StatutPaiement.ECHOUE))
                .build();
    }

    @Transactional(readOnly = true)
    public List<RevenusParMoisResponse> getRevenusParMois(int annee) {
        List<Object[]> raw = paiementRepo.revenusParMois(annee);
        return raw.stream().map(r -> {
            int moisNum = ((Number) r[0]).intValue();
            String nomMois = YearMonth.of(annee, moisNum)
                    .getMonth().getDisplayName(TextStyle.SHORT, Locale.FRENCH);
            BigDecimal montant = (BigDecimal) r[1];
            return new RevenusParMoisResponse(nomMois, montant);
        }).toList();
    }

    // ─────────────────────────────────────────────
    //  MAPPERS
    // ─────────────────────────────────────────────

    private Boutique findBoutiqueById(Long id) {
        return boutiqueRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Boutique #" + id + " introuvable"));
    }

    private BoutiqueResponse toResponse(Boutique b) {
        AbonnementResponse aboCurrent = abonnementRepo
                .findTopByBoutiqueOrderByCreatedAtDesc(b)
                .map(this::toAbonnementResponse)
                .orElse(null);

        return BoutiqueResponse.builder()
                .id(b.getId()).nom(b.getNom())
                .proprietaireNom(b.getProprietaireNom())
                .proprietaireId(b.getProprietaireId())
                .email(b.getEmail()).telephone(b.getTelephone())
                .ville(b.getVille()).adresse(b.getAdresse())
                .logoUrl(b.getLogoUrl()).statut(b.getStatut())
                .dateInscription(b.getDateInscription())
                .abonnementActuel(aboCurrent)
                .createdAt(b.getCreatedAt())
                .build();
    }

    private AbonnementResponse toAbonnementResponse(Abonnement a) {
        return AbonnementResponse.builder()
                .id(a.getId())
                .boutiqueId(a.getBoutique().getId())
                .boutiqueNom(a.getBoutique().getNom())
                .plan(toPlanResponse(a.getPlan()))
                .dateDebut(a.getDateDebut()).dateFin(a.getDateFin())
                .statut(a.getStatut()).montant(a.getMontant())
                .essai(a.isEssai()).createdAt(a.getCreatedAt())
                .build();
    }

    private PlanResponse toPlanResponse(Plan p) {
        return PlanResponse.builder()
                .id(p.getId()).nom(p.getNom())
                .prixMensuel(p.getPrixMensuel())
                .maxPointsVente(p.getMaxPointsVente())
                .fonctionnalites(p.getFonctionnalites())
                .actif(p.isActif())
                .build();
    }

    private PaiementResponse toPaiementResponse(Paiement p) {
        return PaiementResponse.builder()
                .id(p.getId())
                .boutiqueId(p.getBoutique().getId())
                .boutiqueNom(p.getBoutique().getNom())
                .montant(p.getMontant()).methode(p.getMethode())
                .statut(p.getStatut()).reference(p.getReference())
                .datePaiement(p.getDatePaiement()).createdAt(p.getCreatedAt())
                .build();
    }
}
