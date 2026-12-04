CREATE TABLE appointment_note (
    id UUID PRIMARY KEY,
    appointment_id UUID NOT NULL REFERENCES appointment(id) ON DELETE CASCADE,
    text VARCHAR(2000) NOT NULL,
    author VARCHAR(120) NOT NULL,
    pinned BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_appointment_note_appointment ON appointment_note(appointment_id);
CREATE INDEX idx_appointment_note_pinned ON appointment_note(appointment_id, pinned);

CREATE TABLE appointment_tag (
    appointment_id UUID NOT NULL REFERENCES appointment(id) ON DELETE CASCADE,
    tag VARCHAR(40) NOT NULL,
    PRIMARY KEY (appointment_id, tag)
);
CREATE INDEX idx_appointment_tag_tag ON appointment_tag(tag);
