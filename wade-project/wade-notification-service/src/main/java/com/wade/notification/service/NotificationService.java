package com.wade.notification.service;

import com.wade.notification.entity.*;
import com.wade.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class NotificationService {

    private final NotificationRepository repo;

    public Notification creer(Long userId, Long boutiqueId,
                               NotificationType type, String titre, String message) {
        Notification n = Notification.builder()
                .userId(userId).boutiqueId(boutiqueId)
                .type(type).titre(titre).message(message)
                .lu(false).build();
        return repo.save(n);
    }

    @Transactional(readOnly = true)
    public List<Notification> getMesNotifications(Long userId, int limit) {
        return repo.findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(0, limit));
    }

    @Transactional(readOnly = true)
    public long getNonLues(Long userId) {
        return repo.countByUserIdAndLuFalse(userId);
    }

    public void marquerLu(Long id) {
        repo.marquerLu(id);
    }

    public void marquerToutLu(Long userId) {
        repo.marquerToutLu(userId);
    }

    // ─── Notifications système générées automatiquement ───

    public void notifierAlerteStock(Long userId, Long boutiqueId, String produitNom, int quantite) {
        creer(userId, boutiqueId, NotificationType.WARNING,
                "⚠️ Alerte Stock",
                "Le produit \"" + produitNom + "\" est presque épuisé (reste : " + quantite + " unités).");
    }

    public void notifierRuptureStock(Long userId, Long boutiqueId, String produitNom) {
        creer(userId, boutiqueId, NotificationType.ERROR,
                "🔴 Rupture de Stock",
                "Le produit \"" + produitNom + "\" est en rupture de stock.");
    }

    public void notifierAbonnementExpire(Long userId, Long boutiqueId, String boutique, int joursRestants) {
        creer(userId, boutiqueId, NotificationType.WARNING,
                "📅 Abonnement bientôt expiré",
                "L'abonnement de " + boutique + " expire dans " + joursRestants + " jour(s). Renouvelez dès maintenant.");
    }

    public void notifierPaiementRecu(Long userId, Long boutiqueId, String montant) {
        creer(userId, boutiqueId, NotificationType.SUCCESS,
                "✅ Paiement Confirmé",
                "Votre paiement de " + montant + " FCFA a bien été reçu.");
    }
}
