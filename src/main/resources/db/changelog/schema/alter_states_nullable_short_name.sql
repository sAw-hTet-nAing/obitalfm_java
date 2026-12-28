--liquibase formatted sql

--changeset orbitalfm:alter_states_nullable_short_name
ALTER TABLE states
    ALTER COLUMN short_name DROP NOT NULL;