--liquibase formatted sql

--changeset orbitalfm:create_station_languages_table
CREATE TABLE station_languages
(
    station_id    BIGINT      NOT NULL,
    language_code VARCHAR(16) NOT NULL,
    language_name VARCHAR(80) NOT NULL,
    CONSTRAINT pk_station_languages PRIMARY KEY (station_id, language_code),
    CONSTRAINT fk_station_languages_station_id FOREIGN KEY (station_id)
        REFERENCES stations (id) ON DELETE CASCADE
);

--changeset orbitalfm:create_station_languages_table_index_language_code
CREATE INDEX idx_station_languages_language_code ON station_languages (language_code);