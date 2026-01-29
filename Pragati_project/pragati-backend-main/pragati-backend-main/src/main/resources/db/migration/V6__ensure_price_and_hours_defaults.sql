-- Flyway V6: Ensure price_per_hour in service_offerings and hours in bookings have NOT NULL defaults
-- Works for MySQL; adjust types/syntax if your DB is different.

-- 1) Ensure price_per_hour exists and backfill from legacy `price` if present
ALTER TABLE service_offerings
  ADD COLUMN IF NOT EXISTS price_per_hour DOUBLE;

UPDATE service_offerings
SET price_per_hour = COALESCE(price_per_hour, price, 0.0)
WHERE price_per_hour IS NULL;

ALTER TABLE service_offerings
  MODIFY COLUMN price_per_hour DOUBLE NOT NULL DEFAULT 0.0;

-- 2) Ensure bookings.hours exists and has default 1
ALTER TABLE bookings
  ADD COLUMN IF NOT EXISTS hours INT;

UPDATE bookings
SET hours = COALESCE(hours, 1)
WHERE hours IS NULL;

ALTER TABLE bookings
  MODIFY COLUMN hours INT NOT NULL DEFAULT 1;
