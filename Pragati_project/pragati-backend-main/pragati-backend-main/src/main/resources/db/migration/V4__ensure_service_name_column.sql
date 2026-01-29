-- Flyway V4: Ensure `service_name` column exists in service_offerings and is NOT NULL with default.
-- This migration is written for MySQL.

-- 1) Add `service_name` column if missing
ALTER TABLE service_offerings
  ADD COLUMN IF NOT EXISTS `service_name` VARCHAR(255);

-- 2) If `name` column exists, copy its values into `service_name` where missing
SET @has_name_col = (
  SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'service_offerings' AND COLUMN_NAME = 'name'
);

IF @has_name_col > 0 THEN
  UPDATE service_offerings
  SET service_name = COALESCE(service_name, `name`)
  WHERE service_name IS NULL OR service_name = '';
END IF;

-- 3) Backfill any remaining NULL/empty service_name with 'Unnamed Service'
UPDATE service_offerings
SET service_name = 'Unnamed Service'
WHERE service_name IS NULL OR service_name = '';

-- 4) Make the column NOT NULL with default
ALTER TABLE service_offerings
  MODIFY COLUMN service_name VARCHAR(255) NOT NULL DEFAULT 'Unnamed Service';
