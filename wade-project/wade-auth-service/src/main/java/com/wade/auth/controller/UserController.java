package com.wade.auth.controller;

import com.wade.auth.dto.AuthDtos.*;
import com.wade.auth.dto.ResponseDtos.*;
import com.wade.auth.entity.User;
import com.wade.auth.repository.UserRepository;
import com.wade.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Gestion Utilisateurs")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserRepository userRepository;
    private final AuthService authService;
    private final PasswordEncoder passwordEncoder;

    // ─── ADMIN : créer un utilisateur (propriétaire, gestionnaire) ───
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('OWNER')")
    @Operation(summary = "Créer un utilisateur")
    public ResponseEntity<ApiResponse<UserInfoResponse>> createUser(
            @Valid @RequestBody CreateUserRequest request) {
        UserInfoResponse user = authService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Utilisateur créé avec succès", user));
    }

    // ─── Récupérer un utilisateur ───
    @GetMapping("/{id}")
    @Operation(summary = "Détail d'un utilisateur")
    public ResponseEntity<ApiResponse<UserInfoResponse>> getUser(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        return ResponseEntity.ok(ApiResponse.ok(authService.mapToUserInfo(user)));
    }

    // ─── Gestionnaires d'une boutique ───
    @GetMapping("/boutique/{boutiqueId}/gestionnaires")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OWNER')")
    @Operation(summary = "Liste des gestionnaires d'une boutique")
    public ResponseEntity<ApiResponse<List<UserInfoResponse>>> getGestionnaires(
            @PathVariable Long boutiqueId) {
        List<UserInfoResponse> gestionnaires = userRepository
                .findByBoutiqueId(boutiqueId)
                .stream()
                .map(authService::mapToUserInfo)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(gestionnaires));
    }

    // ─── Modifier un utilisateur ───
    @PutMapping("/{id}")
    @Operation(summary = "Modifier un utilisateur")
    public ResponseEntity<ApiResponse<UserInfoResponse>> updateUser(
            @PathVariable Long id,
            @RequestBody UpdateUserRequest request,
            @AuthenticationPrincipal User currentUser) {

        // Un utilisateur peut modifier son propre profil, un admin peut tout modifier
        if (!currentUser.getId().equals(id) && !currentUser.getRole().name().equals("ADMIN")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Accès non autorisé"));
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        if (request.getNom() != null) user.setNom(request.getNom());
        if (request.getTelephone() != null) user.setTelephone(request.getTelephone());
        if (request.getPhotoUrl() != null) user.setPhotoUrl(request.getPhotoUrl());

        userRepository.save(user);
        return ResponseEntity.ok(ApiResponse.ok("Profil mis à jour", authService.mapToUserInfo(user)));
    }

    // ─── Activer/Désactiver un utilisateur ───
    @PatchMapping("/{id}/statut")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OWNER')")
    @Operation(summary = "Activer ou désactiver un utilisateur")
    public ResponseEntity<ApiResponse<UserInfoResponse>> toggleStatus(
            @PathVariable Long id,
            @RequestParam boolean actif) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        user.setActif(actif);
        userRepository.save(user);
        return ResponseEntity.ok(ApiResponse.ok(
                actif ? "Utilisateur activé" : "Utilisateur désactivé",
                authService.mapToUserInfo(user)
        ));
    }
}
