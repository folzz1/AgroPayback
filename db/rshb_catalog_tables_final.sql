BEGIN;

CREATE TABLE manufacturer
(
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name TEXT NOT NULL UNIQUE
);

CREATE TABLE equipment_category
(
    id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    parent_id BIGINT REFERENCES equipment_category (id),
    code      TEXT NOT NULL UNIQUE,
    name      TEXT NOT NULL
);

CREATE TABLE equipment_model
(
    id                   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code                 TEXT   NOT NULL UNIQUE,
    manufacturer_id      BIGINT REFERENCES manufacturer (id),
    category_id          BIGINT NOT NULL REFERENCES equipment_category (id),
    model_name           TEXT   NOT NULL,
    equipment_kind       TEXT   NOT NULL,
    technical_specs      JSONB  NOT NULL DEFAULT '{}'::jsonb,
    technical_source_url TEXT,
    UNIQUE NULLS NOT DISTINCT (manufacturer_id, category_id, model_name)
);

CREATE TABLE tractor_spec
(
    equipment_id     BIGINT PRIMARY KEY REFERENCES equipment_model (id) ON DELETE CASCADE,
    engine_power_hp  NUMERIC(12, 3),
    max_pto_power_kw NUMERIC(12, 3),
    pto_rpm          INTEGER[],
    traction_class   TEXT
);

CREATE TABLE combine_spec
(
    equipment_id          BIGINT PRIMARY KEY REFERENCES equipment_model (id) ON DELETE CASCADE,
    harvesting_type       TEXT,
    engine_power_hp       NUMERIC(12, 3),
    grain_tank_capacity_l NUMERIC(14, 3),
    throughput_tph        NUMERIC(14, 3)
);

CREATE TABLE attachment_spec
(
    equipment_id        BIGINT PRIMARY KEY REFERENCES equipment_model (id) ON DELETE CASCADE,
    mount_type          TEXT,
    drive_type          TEXT,
    min_engine_power_hp NUMERIC(12, 3),
    min_pto_power_hp    NUMERIC(12, 3),
    required_pto_rpm    INTEGER,
    working_width_m     NUMERIC(12, 3)
);

CREATE TABLE operation_type
(
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code               TEXT NOT NULL UNIQUE,
    name               TEXT NOT NULL,
    calculation_method TEXT NOT NULL
);

CREATE TABLE crop
(
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code TEXT NOT NULL UNIQUE,
    name TEXT NOT NULL
);

CREATE TABLE equipment_capability
(
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    equipment_id BIGINT NOT NULL REFERENCES equipment_model (id) ON DELETE CASCADE,
    operation_id BIGINT NOT NULL REFERENCES operation_type (id),
    crop_id      BIGINT REFERENCES crop (id),
    source_url   TEXT,
    UNIQUE NULLS NOT DISTINCT (equipment_id, operation_id, crop_id)
);

CREATE TABLE catalog_source
(
    id       BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code     TEXT NOT NULL UNIQUE,
    name     TEXT NOT NULL,
    base_url TEXT
);

CREATE TABLE catalog_offer
(
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    equipment_id     BIGINT NOT NULL REFERENCES equipment_model (id) ON DELETE CASCADE,
    source_id        BIGINT NOT NULL REFERENCES catalog_source (id),
    external_item_id TEXT,
    offer_url        TEXT   NOT NULL,
    seller_name      TEXT,
    price            NUMERIC(20, 2),
    currency         TEXT,
    price_type       TEXT,
    description      TEXT,
    checked_at       TIMESTAMPTZ,
    UNIQUE (source_id, offer_url)
);
CREATE UNIQUE INDEX ux_catalog_offer_external_item
    ON catalog_offer (source_id, external_item_id) WHERE external_item_id IS NOT NULL;

CREATE INDEX ix_equipment_category ON equipment_model (category_id);
CREATE INDEX ix_equipment_kind ON equipment_model (equipment_kind);
CREATE INDEX ix_equipment_json ON equipment_model USING GIN(technical_specs);
CREATE INDEX ix_capability_operation ON equipment_capability (operation_id);
CREATE INDEX ix_capability_crop ON equipment_capability (crop_id);
CREATE INDEX ix_offer_equipment ON catalog_offer (equipment_id);

COMMIT;