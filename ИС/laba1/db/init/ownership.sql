BEGIN;

-- Existing records keep NULL: their creator is unknown, so the API makes them read-only.
ALTER TABLE flat
    ADD COLUMN IF NOT EXISTS owner_id BIGINT
        CONSTRAINT fk_flat_owner REFERENCES app_user(id) ON DELETE RESTRICT;

ALTER TABLE house
    ADD COLUMN IF NOT EXISTS owner_id BIGINT
        CONSTRAINT fk_house_owner REFERENCES app_user(id) ON DELETE RESTRICT;

ALTER TABLE coordinates
    ADD COLUMN IF NOT EXISTS owner_id BIGINT
        CONSTRAINT fk_coordinates_owner REFERENCES app_user(id) ON DELETE RESTRICT;

COMMIT;
