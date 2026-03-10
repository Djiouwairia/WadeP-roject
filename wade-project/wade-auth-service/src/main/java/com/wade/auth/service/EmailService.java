package com.wade.auth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Async
    public void sendPasswordResetEmail(String to, String nom, String token) {
        String resetUrl = "http://localhost:3000/reset-password?token=" + token;
        String html = buildPasswordResetHtml(nom, resetUrl);
        sendEmail(to, "Réinitialisation de votre mot de passe WADE", html);
    }

    @Async
    public void sendWelcomeEmail(String to, String nom, String tempPassword) {
        String html = buildWelcomeHtml(nom, to, tempPassword);
        sendEmail(to, "Bienvenue sur WADE - Vos identifiants de connexion", html);
    }

    @Async
    public void sendSubscriptionExpiryWarning(String to, String nomBoutique, int daysLeft) {
        String html = buildSubscriptionWarningHtml(nomBoutique, daysLeft);
        sendEmail(to, "⚠️ Votre abonnement WADE expire dans " + daysLeft + " jour(s)", html);
    }

    private void sendEmail(String to, String subject, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail, "WADE - Gestion Boutiques");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            mailSender.send(message);
            log.info("Email envoyé à: {}", to);
        } catch (MessagingException | java.io.UnsupportedEncodingException e) {
            log.error("Échec envoi email à {}: {}", to, e.getMessage());
        }
    }

    private String buildPasswordResetHtml(String nom, String resetUrl) {
        return """
            <!DOCTYPE html>
            <html>
            <head><meta charset="UTF-8"></head>
            <body style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; background: #f8fafc;">
                <div style="background: #1E3A5F; padding: 30px; text-align: center;">
                    <h1 style="color: white; margin: 0;">WADE</h1>
                    <p style="color: #94a3b8; margin: 5px 0 0;">Gestion des Boutiques</p>
                </div>
                <div style="background: white; padding: 40px; border-radius: 0 0 8px 8px;">
                    <h2 style="color: #1E3A5F;">Bonjour %s,</h2>
                    <p>Vous avez demandé la réinitialisation de votre mot de passe.</p>
                    <p>Cliquez sur le bouton ci-dessous (valable 24 heures) :</p>
                    <div style="text-align: center; margin: 30px 0;">
                        <a href="%s" style="background: #2563EB; color: white; padding: 14px 28px; border-radius: 6px; text-decoration: none; font-weight: bold;">
                            Réinitialiser mon mot de passe
                        </a>
                    </div>
                    <p style="color: #6b7280; font-size: 14px;">Si vous n'avez pas fait cette demande, ignorez cet email.</p>
                    <hr style="border: none; border-top: 1px solid #e5e7eb; margin: 30px 0;">
                    <p style="color: #9ca3af; font-size: 12px; text-align: center;">
                        WADE Business Technologies · Sénégal 🇸🇳
                    </p>
                </div>
            </body>
            </html>
            """.formatted(nom, resetUrl);
    }

    private String buildWelcomeHtml(String nom, String email, String tempPassword) {
        return """
            <!DOCTYPE html>
            <html>
            <body style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; background: #f8fafc;">
                <div style="background: #1E3A5F; padding: 30px; text-align: center;">
                    <h1 style="color: white; margin: 0;">WADE</h1>
                </div>
                <div style="background: white; padding: 40px;">
                    <h2 style="color: #1E3A5F;">Bienvenue sur WADE, %s ! 🎉</h2>
                    <p>Votre compte a été créé avec succès. Voici vos identifiants :</p>
                    <div style="background: #f0f4ff; padding: 20px; border-radius: 8px; margin: 20px 0; border-left: 4px solid #2563EB;">
                        <p style="margin: 5px 0;"><strong>Email :</strong> %s</p>
                        <p style="margin: 5px 0;"><strong>Mot de passe temporaire :</strong> %s</p>
                    </div>
                    <p style="color: #dc2626;">⚠️ Changez votre mot de passe dès votre première connexion.</p>
                    <div style="text-align: center; margin: 30px 0;">
                        <a href="http://localhost:3000/login" style="background: #2563EB; color: white; padding: 14px 28px; border-radius: 6px; text-decoration: none; font-weight: bold;">
                            Se connecter à WADE
                        </a>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(nom, email, tempPassword);
    }

    private String buildSubscriptionWarningHtml(String nomBoutique, int daysLeft) {
        return """
            <!DOCTYPE html>
            <html>
            <body style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto;">
                <div style="background: #1E3A5F; padding: 30px; text-align: center;">
                    <h1 style="color: white; margin: 0;">WADE</h1>
                </div>
                <div style="background: white; padding: 40px;">
                    <h2 style="color: #ea580c;">⚠️ Abonnement bientôt expiré</h2>
                    <p>L'abonnement de la boutique <strong>%s</strong> expire dans <strong>%d jour(s)</strong>.</p>
                    <p>Pour continuer à utiliser WADE sans interruption, renouvelez votre abonnement.</p>
                    <div style="text-align: center; margin: 30px 0;">
                        <a href="http://localhost:3000/owner/abonnement" style="background: #ea580c; color: white; padding: 14px 28px; border-radius: 6px; text-decoration: none;">
                            Renouveler mon abonnement
                        </a>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(nomBoutique, daysLeft);
    }
}
