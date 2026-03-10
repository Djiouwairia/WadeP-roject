package com.wade.auth.service;

import com.wade.auth.config.JwtUtil;
import com.wade.auth.dto.AuthDtos.*;
import com.wade.auth.dto.ResponseDtos.*;
import com.wade.auth.entity.RefreshToken;
import com.wade.auth.entity.User;
import com.wade.auth.repository.RefreshTokenRepository;
import com.wade.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Value("${wade.jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    // ─── LOGIN ───
    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        } catch (DisabledException e) {
            throw new RuntimeException("Compte désactivé. Contactez WADE.");
        } catch (BadCredentialsException e) {
            throw new BadCredentialsException("Email ou mot de passe incorrect.");
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable"));

        // Mise à jour dernière connexion
        user.setDerniereConnexion(LocalDateTime.now());
        userRepository.save(user);

        // Révoquer les anciens refresh tokens
        refreshTokenRepository.revokeAllUserTokens(user);

        String accessToken = jwtUtil.generateAccessToken(user);
        String refreshToken = createRefreshToken(user);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .user(mapToUserInfo(user))
                .build();
    }

    // ─── REFRESH TOKEN ───
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new RuntimeException("Refresh token invalide"));

        if (!refreshToken.isValid()) {
            throw new RuntimeException("Refresh token expiré ou révoqué. Reconnectez-vous.");
        }

        User user = refreshToken.getUser();

        // Révoquer l'ancien et créer un nouveau
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);

        String newAccessToken = jwtUtil.generateAccessToken(user);
        String newRefreshToken = createRefreshToken(user);

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .user(mapToUserInfo(user))
                .build();
    }

    // ─── LOGOUT ───
    public void logout(String refreshToken) {
        refreshTokenRepository.findByToken(refreshToken).ifPresent(token -> {
            token.setRevoked(true);
            refreshTokenRepository.save(token);
        });
    }

    // ─── MOT DE PASSE OUBLIÉ ───
    public void forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("Aucun compte avec cet email"));

        String token = UUID.randomUUID().toString();
        user.setResetPasswordToken(token);
        user.setResetPasswordExpires(LocalDateTime.now().plusHours(24));
        userRepository.save(user);

        emailService.sendPasswordResetEmail(user.getEmail(), user.getNom(), token);
        log.info("Email de réinitialisation envoyé à: {}", user.getEmail());
    }

    // ─── RÉINITIALISATION MOT DE PASSE ───
    public void resetPassword(ResetPasswordRequest request) {
        User user = userRepository.findByResetPasswordToken(request.getToken())
                .orElseThrow(() -> new RuntimeException("Token invalide ou expiré"));

        if (user.getResetPasswordExpires() == null ||
            LocalDateTime.now().isAfter(user.getResetPasswordExpires())) {
            throw new RuntimeException("Ce lien de réinitialisation a expiré (24h)");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setResetPasswordToken(null);
        user.setResetPasswordExpires(null);
        userRepository.save(user);

        // Révoquer tous les refresh tokens existants
        refreshTokenRepository.revokeAllUserTokens(user);
        log.info("Mot de passe réinitialisé pour: {}", user.getEmail());
    }

    // ─── CHANGER MOT DE PASSE ───
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable"));

        if (!passwordEncoder.matches(request.getAncienMotDePasse(), user.getPassword())) {
            throw new BadCredentialsException("Ancien mot de passe incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.getNouveauMotDePasse()));
        userRepository.save(user);
        refreshTokenRepository.revokeAllUserTokens(user);
    }

    // ─── CRÉER UN UTILISATEUR ───
    public UserInfoResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Un compte avec cet email existe déjà");
        }

        User user = User.builder()
                .nom(request.getNom())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .telephone(request.getTelephone())
                .role(request.getRole())
                .boutiqueId(request.getBoutiqueId())
                .actif(true)
                .build();

        userRepository.save(user);
        emailService.sendWelcomeEmail(user.getEmail(), user.getNom(), request.getPassword());
        return mapToUserInfo(user);
    }

    // ─── HELPERS ───

    private String createRefreshToken(User user) {
        RefreshToken token = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .expiresAt(LocalDateTime.now().plusSeconds(refreshTokenExpiration / 1000))
                .revoked(false)
                .build();
        return refreshTokenRepository.save(token).getToken();
    }

    public UserInfoResponse mapToUserInfo(User user) {
        return UserInfoResponse.builder()
                .id(user.getId())
                .nom(user.getNom())
                .email(user.getEmail())
                .telephone(user.getTelephone())
                .role(user.getRole())
                .boutiqueId(user.getBoutiqueId())
                .photoUrl(user.getPhotoUrl())
                .actif(user.isActif())
                .derniereConnexion(user.getDerniereConnexion())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
