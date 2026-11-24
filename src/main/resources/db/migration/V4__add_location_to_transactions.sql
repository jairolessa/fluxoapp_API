ALTER TABLE transactions ADD COLUMN latitude DOUBLE PRECISION;
ALTER TABLE transactions ADD COLUMN longitude DOUBLE PRECISION;
ALTER TABLE transactions ADD COLUMN location_label VARCHAR(200);

ALTER TABLE transactions ADD CONSTRAINT ck_transactions_location_pair
    CHECK ((latitude IS NULL AND longitude IS NULL) OR (latitude IS NOT NULL AND longitude IS NOT NULL));
ALTER TABLE transactions ADD CONSTRAINT ck_transactions_latitude
    CHECK (latitude IS NULL OR (latitude BETWEEN -90 AND 90));
ALTER TABLE transactions ADD CONSTRAINT ck_transactions_longitude
    CHECK (longitude IS NULL OR (longitude BETWEEN -180 AND 180));
