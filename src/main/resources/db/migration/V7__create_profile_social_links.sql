CREATE TABLE profile_social_links (
    id UUID PRIMARY KEY,
    profile_id UUID NOT NULL REFERENCES developer_profile(id) ON DELETE CASCADE,
    network VARCHAR(40) NOT NULL,
    handle VARCHAR(180) NOT NULL,
    url VARCHAR(300) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0
);

CREATE INDEX idx_profile_social_links_profile_order
    ON profile_social_links (profile_id, display_order);
