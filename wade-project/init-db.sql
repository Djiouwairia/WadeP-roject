-- ─── Création des bases de données par microservice ───
CREATE DATABASE IF NOT EXISTS wade_auth_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS wade_boutique_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS wade_product_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS wade_sales_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS wade_notification_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- ─── Seed: Admin par défaut (mot de passe: wade@admin2024) ───
USE wade_auth_db;

INSERT IGNORE INTO users (nom, email, password, role, actif, created_at, updated_at)
VALUES (
  'Administrateur WADE',
  'admin@wade.sn',
  '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQyCgCHLQqHCKfUHc6l5VNsV2',  -- wade@admin2024
  'ADMIN',
  true,
  NOW(),
  NOW()
) ON DUPLICATE KEY UPDATE nom = nom;
