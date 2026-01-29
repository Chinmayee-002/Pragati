-- Flyway migration V5: Copy missing rows from legacy `services` into `service_offerings` using current column names
-- This migration maps legacy column names (name, price) to the current schema used by the JPA entity
-- It is idempotent: will only insert rows whose id is not already present in service_offerings.

INSERT INTO service_offerings (id, service_name, description, price_per_hour, category, duration_hours, image_url, provider_id, is_active, created_at, updated_at)
SELECT s.id, s.name, s.description, s.price, s.category, s.duration_hours, s.image_url, s.provider_id, s.is_active, s.created_at, s.updated_at
FROM services s
LEFT JOIN service_offerings so ON so.id = s.id
WHERE so.id IS NULL;
