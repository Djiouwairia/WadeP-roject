# WADE — Gestion des Boutiques d'Alimentation 🇸🇳

> Plateforme SaaS de gestion des boutiques — Wade Business Technologies

## Stack Technique

| Couche | Technologie |
|--------|-------------|
| Frontend | Next.js 14 + TypeScript + Tailwind CSS |
| Backend | Spring Boot 3.x (Java 17) |
| Base de données | MySQL 8.x |
| Auth | JWT (Access + Refresh Token) |
| Architecture | Microservices + Spring Cloud Gateway |

## Architecture Microservices

```
wade-project/
├── wade-api-gateway/          → Port 8080 (point d'entrée)
├── wade-auth-service/         → Port 8081 (Auth + Users + JWT)
├── wade-boutique-service/     → Port 8082 (Boutiques + Abonnements + Paiements)
├── wade-product-service/      → Port 8083 (Produits + Stock + Inventaire)
├── wade-sales-service/        → Port 8084 (Ventes + Tickets + Rapports)
├── wade-notification-service/ → Port 8085 (Notifications + Email)
├── wade-frontend/             → Port 3000 (Next.js)
├── docker-compose.yml
└── init-db.sql
```

## Démarrage Rapide

### Option 1 : Docker Compose (Recommandé)

```bash
# Cloner et démarrer tout le stack
git clone <repo> wade-project
cd wade-project
docker-compose up -d

# Vérifier que tout tourne
docker-compose ps
```

L'application sera disponible sur http://localhost:3000

### Option 2 : Développement Local

#### Prérequis
- Java 17+
- Maven 3.8+
- Node.js 18+
- MySQL 8.x

#### Backend — Auth Service

```bash
cd wade-auth-service

# Créer la BDD
mysql -u root -p -e "CREATE DATABASE wade_auth_db;"

# Configurer les variables (src/main/resources/application.yml)
# DB_USERNAME, DB_PASSWORD, JWT_SECRET

# Lancer
mvn spring-boot:run
```

#### Frontend

```bash
cd wade-frontend
npm install
cp .env.example .env.local
# NEXT_PUBLIC_API_URL=http://localhost:8080
npm run dev
```

## Comptes de test

| Rôle | Email | Mot de passe |
|------|-------|--------------|
| Admin | admin@wade.sn | wade@admin2024 |

## API Documentation

Swagger UI disponible sur :
- Auth Service : http://localhost:8081/swagger-ui.html
- Gateway : http://localhost:8080/actuator/gateway

## Variables d'Environnement

### Backend (.env ou application.yml)
```
DB_USERNAME=root
DB_PASSWORD=wade2024
JWT_SECRET=wade-super-secret-key-2024-minimum-256-bits
MAIL_HOST=smtp.gmail.com
MAIL_USERNAME=noreply@wade.sn
MAIL_PASSWORD=your-password
```

### Frontend (.env.local)
```
NEXT_PUBLIC_API_URL=http://localhost:8080
```

## Équipe

| Rôle | Membre |
|------|--------|
| Chef de Projet | Diouwieratou Bâ |
| Backend | Adama Diang Diallo, Ibrahima Ndoye, Mamadou Dieng, Diouwieratou Bâ |
| Frontend | Mamadou Dieng, Diouwieratou Bâ |
| Base de Données | Mamadou Lamine Cissoko, Amadou Ndour |
| Tests & QA | Amadou Ndour, Mouhamadou Moustapha Ndiaye |
| Formation & Support | Abdoul Karim Fall |

---
*WADE Business Technologies · Sénégal 🇸🇳 · 2026*
