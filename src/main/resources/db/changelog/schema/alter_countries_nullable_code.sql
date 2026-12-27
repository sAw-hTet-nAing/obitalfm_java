--liquibase formatted sql

--changeset orbitalfm:alter_countries_nullable_code
ALTER TABLE countries
    ALTER COLUMN code DROP NOT NULL;