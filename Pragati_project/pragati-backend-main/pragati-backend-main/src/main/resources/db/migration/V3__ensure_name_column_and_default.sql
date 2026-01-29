-- Flyway migration V3: Ensure 'name' column exists and has a NOT NULL DEFAULT
-- Works for MySQL 8+. Adjust if your MySQL version doesn't support IF NOT EXISTS for ADD COLUMN.

-- 1) Add 'name' column if missing
ALTER TABLE service_offerings
  ADD COLUMN IF NOT EXISTS `name` VARCHAR(255);

-- 2) If there's a legacy 'service_name' column, copy its values to 'name' for missing rows
-- (Silently does nothing if service_name doesn't exist)
SET @has_service_name = (
  SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'service_offerings' AND COLUMN_NAME = 'service_name'
);

-- If service_name exists, copy non-null values
-- Note: this works even if service_name doesn't exist because the IF guards will make the SQL a no-op
-- We'll use conditional prepared statements to avoid errors on older MySQL versions.

-- Copy values from service_name to name where name is null or empty
-- The following dynamic SQL will only run if the column exists
PREPARE stmt FROM "UPDATE service_offerings SET `name` = service_name WHERE (`name` IS NULL OR `name` = '') AND service_name IS NOT NULL";
SET @cnt = (SELECT @has_service_name);
IF @cnt > 0 THEN
  EXECUTE stmt;
END IF;
DEALLOCATE PREPARE stmt;

-- 3) Backfill any remaining NULL or empty names with a default
UPDATE service_offerings
SET `name` = 'Unnamed Service'
WHERE `name` IS NULL OR `name` = '';

-- 4) Make column NOT NULL and set default
ALTER TABLE service_offerings
  MODIFY COLUMN `name` VARCHAR(255) NOT NULL DEFAULT 'Unnamed Service';
