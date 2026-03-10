package com.wade.notification.controller;

import com.wade.notification.entity.*;
import com.wade.notification.service.NotificationService;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Slf4j
public class NotificationController {

    private final NotificationService service;

    @GetMapping
    public ResponseEntity<?> getMesNotifications(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(ApiResp.ok(service.getMesNotifications(userId, limit)));
    }

    @GetMapping("/non-lues-count")
    public ResponseEntity<?> getNonLues(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(ApiResp.ok(Map.of("count", service.getNonLues(userId))));
    }

    @PatchMapping("/{id}/lire")
    public ResponseEntity<?> marquerLu(@PathVariable Long id) {
        service.marquerLu(id);
        return ResponseEntity.ok(ApiResp.ok(null));
    }

    @PatchMapping("/lire-tout")
    public ResponseEntity<?> marquerToutLu(@RequestHeader("X-User-Id") Long userId) {
        service.marquerToutLu(userId);
        return ResponseEntity.ok(ApiResp.ok("Toutes les notifications marquées comme lues"));
    }

    // Endpoint interne appelé par les autres services
    @PostMapping("/interne")
    public ResponseEntity<?> creerInterne(@RequestBody Map<String, Object> req) {
        Long userId    = Long.valueOf(req.get("userId").toString());
        Long boutiqueId = req.get("boutiqueId") != null
                ? Long.valueOf(req.get("boutiqueId").toString()) : null;
        NotificationType type = NotificationType.valueOf(req.getOrDefault("type", "INFO").toString());
        String titre   = req.get("titre").toString();
        String message = req.get("message").toString();
        service.creer(userId, boutiqueId, type, titre, message);
        return ResponseEntity.ok(ApiResp.ok("Notification créée"));
    }

    // Wrapper minimal
    record ApiResp<T>(boolean success, T data, LocalDateTime timestamp) {
        static <T> ApiResp<T> ok(T data) {
            return new ApiResp<>(true, data, LocalDateTime.now());
        }
    }
}
