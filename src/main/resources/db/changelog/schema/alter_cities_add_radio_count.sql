--liquibase formatted sql

--changeset orbitalfm:alter_cities_add_radio_count
ALTER TABLE cities
    ADD COLUMN radio_count BIGINT NOT NULL DEFAULT 0;

--changeset orbitalfm:alter_cities_add_radio_count_index
CREATE INDEX idx_cities_radio_count ON cities (radio_count DESC);