--liquibase formatted sql

--changeset orbitalfm:alter_states_add_audit_columns
ALTER TABLE states
    ADD COLUMN created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    ADD COLUMN updated_at TIMESTAMPTZ;

--changeset orbitalfm:alter_states_add_country_fk
ALTER TABLE states
    ADD CONSTRAINT fk_states_country FOREIGN KEY (country_id) REFERENCES countries (id);
