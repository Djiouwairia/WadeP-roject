package com.wade.boutique.entity;

import com.wade.boutique.enums.StatutBoutique;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "boutiques")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Boutique {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(name = "proprietaire_nom", nullable = false)
    private String proprietaireNom;

    @Column(name = "proprietaire_id", nullable = false)
    private Long proprietaireId; // ID dans wade-auth-service

    @Column(unique = true)
    private String email;

    private String telephone;
    private String adresse;
    private String ville;

    @Column(name = "logo_url")
    private String logoUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StatutBoutique statut = StatutBoutique.ESSAI;

    @Column(name = "date_inscription", updatable = false)
    @Builder.Default
    private LocalDateTime dateInscription = LocalDateTime.now();

    @OneToMany(mappedBy = "boutique", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Abonnement> abonnements = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
