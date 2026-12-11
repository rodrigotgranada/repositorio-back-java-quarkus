ALTER TABLE developer_profile
    ADD COLUMN IF NOT EXISTS instagram_url VARCHAR(255),
    ADD COLUMN IF NOT EXISTS twitter_url VARCHAR(255);
