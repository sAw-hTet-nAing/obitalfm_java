--liquibase formatted sql

--changeset orbitalfm:create_station_country_popularity_table
CREATE TABLE station_country_popularity
(
    station_id       BIGINT      NOT NULL,
    country_code     VARCHAR(10) NOT NULL,
    popularity_score INTEGER     NOT NULL DEFAULT 0,
    CONSTRAINT pk_station_country_popularity PRIMARY KEY (station_id, country_code),
    CONSTRAINT fk_station_country_popularity_station_id FOREIGN KEY (station_id)
        REFERENCES stations (id) ON DELETE CASCADE
);