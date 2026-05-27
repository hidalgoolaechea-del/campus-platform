-- Production schema patch for common missing tables/columns.
-- Safe to run multiple times (uses IF NOT EXISTS).

CREATE TABLE IF NOT EXISTS material_like (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  material_id BIGINT NOT NULL,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE material_like ADD COLUMN IF NOT EXISTS type VARCHAR(20) DEFAULT 'material';

CREATE TABLE IF NOT EXISTS material_collect (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  material_id BIGINT NOT NULL,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE material_collect ADD COLUMN IF NOT EXISTS type VARCHAR(20) DEFAULT 'material';
