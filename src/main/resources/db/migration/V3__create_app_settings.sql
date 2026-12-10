CREATE TABLE app_settings (
    id UUID PRIMARY KEY,
    email_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    email_from VARCHAR(160) NOT NULL,
    email_to VARCHAR(160),
    storage_provider VARCHAR(32) NOT NULL DEFAULT 'local',
    firebase_bucket VARCHAR(160),
    firebase_folder VARCHAR(120) NOT NULL DEFAULT 'portfolio',
    storage_public_base_url VARCHAR(255) NOT NULL DEFAULT '/public/media',
    updated_at TIMESTAMPTZ NOT NULL
);
