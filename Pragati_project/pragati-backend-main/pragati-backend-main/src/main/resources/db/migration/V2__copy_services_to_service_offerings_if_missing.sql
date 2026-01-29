-- Flyway migration V2: Copy missing rows from `services` to `service_offerings`.
-- This assumes both tables exist and columns are compatible. The INSERT copies rows that are present in `services` but missing in `service_offerings`.

-- If `services` table does not exist, this will fail; Flyway will report an error. Adjust if your schema differs.

INSERT INTO service_offerings (id, name, description, price, category, duration_hours, image_url, provider_id, is_active, created_at, updated_at)
SELECT s.id, s.name, s.description, s.price, s.category, s.duration_hours, s.image_url, s.provider_id, s.is_active, s.created_at, s.updated_at
FROM services s
LEFT JOIN service_offerings so ON so.id = s.id
WHERE so.id IS NULL;

-- Note: This is idempotent (won't duplicate existing ids). If your service_offerings table has different column names, edit this migration accordingly.
