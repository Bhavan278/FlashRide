-- Flash Ride Baseline Additive Schema Notes (PostgreSQL)
-- Safe, non-destructive additions for existing Supabase/PostgreSQL databases.
-- Hibernate ddl-auto=update creates these automatically for fresh/local databases.

ALTER TABLE booking ADD COLUMN IF NOT EXISTS created_at TIMESTAMP;
ALTER TABLE booking ADD COLUMN IF NOT EXISTS payment_type VARCHAR(32);
ALTER TABLE booking ADD COLUMN IF NOT EXISTS penalty_amount INTEGER DEFAULT 0;
ALTER TABLE booking ADD COLUMN IF NOT EXISTS source_lat DOUBLE PRECISION;
ALTER TABLE booking ADD COLUMN IF NOT EXISTS source_lon DOUBLE PRECISION;
ALTER TABLE booking ADD COLUMN IF NOT EXISTS dest_lat DOUBLE PRECISION;
ALTER TABLE booking ADD COLUMN IF NOT EXISTS dest_lon DOUBLE PRECISION;

ALTER TABLE payment ADD COLUMN IF NOT EXISTS penalty_amount INTEGER DEFAULT 0;
ALTER TABLE payment ADD COLUMN IF NOT EXISTS payment_status VARCHAR(32) DEFAULT 'PAID';
ALTER TABLE payment ADD COLUMN IF NOT EXISTS payment_date DATE;

-- Helpful lookup indexes (idempotent)
CREATE INDEX IF NOT EXISTS idx_booking_customer_id ON booking (customer_id);
CREATE INDEX IF NOT EXISTS idx_booking_vehicle_id ON booking (vehicle_id);
CREATE INDEX IF NOT EXISTS idx_booking_status ON booking (booking_status);
CREATE INDEX IF NOT EXISTS idx_vehicle_city_status ON vehicle (current_city, available_status);
CREATE INDEX IF NOT EXISTS idx_payment_booking_id ON payment (booking_id);
