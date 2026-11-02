BEGIN;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conrelid = 'flat'::regclass
          AND conname = 'fk_flat_house'
          AND confdeltype = 'c'
    ) THEN
        ALTER TABLE flat DROP CONSTRAINT IF EXISTS fk_flat_house;
        ALTER TABLE flat ADD CONSTRAINT fk_flat_house
            FOREIGN KEY (house_id) REFERENCES house(id) ON DELETE CASCADE;
    END IF;
END;
$$;

COMMIT;
