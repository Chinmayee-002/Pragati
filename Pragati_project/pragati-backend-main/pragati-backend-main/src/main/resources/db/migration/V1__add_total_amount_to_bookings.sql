-- Flyway migration: Add total_amount column to bookings and backfill values
-- This migration targets MySQL. If you're using Postgres, adjust types accordingly.

ALTER TABLE bookings
    ADD COLUMN IF NOT EXISTS total_amount DOUBLE NOT NULL DEFAULT 0.0;

-- Backfill existing rows where total_amount might be 0.0 using price*hours
UPDATE bookings
SET total_amount = COALESCE(price, 0) * COALESCE(hours, 1)
WHERE total_amount = 0.0 OR total_amount IS NULL;

-- Ensure column is NOT NULL and has a default
ALTER TABLE bookings
    MODIFY COLUMN total_amount DOUBLE NOT NULL DEFAULT 0.0;
