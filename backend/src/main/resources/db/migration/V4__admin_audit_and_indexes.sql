CREATE TABLE audit_event (
 id UUID PRIMARY KEY,
 user_id UUID REFERENCES user_account(id) ON DELETE SET NULL,
 username VARCHAR(254),
 event_type VARCHAR(60) NOT NULL,
 entity_type VARCHAR(60) NOT NULL,
 entity_id UUID,
 description VARCHAR(1000),
 correlation_id VARCHAR(80),
 created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_audit_created_at ON audit_event(created_at DESC);
CREATE INDEX idx_audit_user ON audit_event(user_id);
CREATE INDEX idx_audit_event_type ON audit_event(event_type);
CREATE INDEX idx_appointment_customer ON appointment(customer_id);
CREATE INDEX idx_appointment_pet ON appointment(pet_id);
CREATE INDEX idx_appointment_service ON appointment(service_id);
CREATE INDEX idx_pet_name ON pet(name);
