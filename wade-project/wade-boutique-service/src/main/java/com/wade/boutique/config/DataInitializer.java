package com.wade.boutique.config;

import com.wade.boutique.entity.Plan;
import com.wade.boutique.repository.PlanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final PlanRepository planRepository;

    @Bean
    public CommandLineRunner initPlans() {
        return args -> {
            if (planRepository.count() == 0) {
                log.info("Initialisation des plans WADE...");

                planRepository.saveAll(List.of(
                    Plan.builder()
                        .nom("Basique")
                        .prixMensuel(new BigDecimal("5000"))
                        .maxPointsVente(1)
                        .fonctionnalites(List.of(
                            "Gestion des produits",
                            "Caisse basique",
                            "Historique des ventes",
                            "1 gestionnaire"
                        ))
                        .actif(true)
                        .build(),

                    Plan.builder()
                        .nom("Standard")
                        .prixMensuel(new BigDecimal("15000"))
                        .maxPointsVente(2)
                        .fonctionnalites(List.of(
                            "Tout le plan Basique",
                            "Rapports avancés",
                            "Alertes stock",
                            "3 gestionnaires",
                            "Export PDF/Excel"
                        ))
                        .actif(true)
                        .build(),

                    Plan.builder()
                        .nom("Premium")
                        .prixMensuel(new BigDecimal("30000"))
                        .maxPointsVente(5)
                        .fonctionnalites(List.of(
                            "Tout le plan Standard",
                            "Multi-points de vente",
                            "Dashboard analytique",
                            "Gestionnaires illimités",
                            "Support prioritaire",
                            "API accès"
                        ))
                        .actif(true)
                        .build()
                ));

                log.info("✓ 3 plans créés : Basique (5 000 F), Standard (15 000 F), Premium (30 000 F)");
            }
        };
    }
}
