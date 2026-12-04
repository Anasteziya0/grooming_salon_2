CREATE TABLE customer (
 id UUID PRIMARY KEY, full_name VARCHAR(120) NOT NULL, phone VARCHAR(32) NOT NULL,
 email VARCHAR(254), notes VARCHAR(1000), archived BOOLEAN NOT NULL DEFAULT FALSE,
 created_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_customer_name ON customer(full_name);
CREATE INDEX idx_customer_phone ON customer(phone);
CREATE TABLE pet (
 id UUID PRIMARY KEY, customer_id UUID NOT NULL REFERENCES customer(id), name VARCHAR(100) NOT NULL,
 species VARCHAR(60) NOT NULL, breed VARCHAR(100), sex VARCHAR(20), age_years INTEGER,
 archived BOOLEAN NOT NULL DEFAULT FALSE, CONSTRAINT chk_pet_age CHECK(age_years IS NULL OR age_years BETWEEN 0 AND 100)
);
CREATE INDEX idx_pet_customer ON pet(customer_id);
CREATE TABLE grooming_service (
 id UUID PRIMARY KEY, name VARCHAR(140) NOT NULL, price NUMERIC(10,2) NOT NULL CHECK(price>=0),
 duration_minutes INTEGER NOT NULL CHECK(duration_minutes BETWEEN 5 AND 600), description VARCHAR(1000), active BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE TABLE appointment (
 id UUID PRIMARY KEY, appointment_code VARCHAR(40) NOT NULL UNIQUE,
 customer_id UUID NOT NULL REFERENCES customer(id), pet_id UUID NOT NULL REFERENCES pet(id),
 service_id UUID NOT NULL REFERENCES grooming_service(id), starts_at TIMESTAMPTZ NOT NULL,
 duration_minutes INTEGER NOT NULL CHECK(duration_minutes BETWEEN 5 AND 720),
 status VARCHAR(24) NOT NULL CHECK(status IN ('NEW','CONFIRMED','IN_PROGRESS','COMPLETED','CANCELLED','NO_SHOW')),
 comment VARCHAR(2000), archived BOOLEAN NOT NULL DEFAULT FALSE, version BIGINT NOT NULL DEFAULT 0,
 created_at TIMESTAMPTZ NOT NULL, updated_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_appointment_starts ON appointment(starts_at);
CREATE INDEX idx_appointment_status ON appointment(status);
CREATE INDEX idx_appointment_archived ON appointment(archived);
