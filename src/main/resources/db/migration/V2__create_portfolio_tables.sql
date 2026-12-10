CREATE TABLE developer_profile (
    id UUID PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    headline VARCHAR(180) NOT NULL,
    pitch TEXT NOT NULL,
    bio TEXT NOT NULL,
    location VARCHAR(120),
    availability_status VARCHAR(40) NOT NULL,
    contact_email VARCHAR(160) NOT NULL,
    github_url VARCHAR(255),
    linkedin_url VARCHAR(255),
    whatsapp_url VARCHAR(255),
    avatar_url VARCHAR(500),
    resume_pdf_url VARCHAR(500),
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE profile_stack_items (
    id UUID PRIMARY KEY,
    profile_id UUID NOT NULL,
    category VARCHAR(80) NOT NULL,
    name VARCHAR(80) NOT NULL,
    display_order INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_profile_stack_profile FOREIGN KEY (profile_id)
        REFERENCES developer_profile (id) ON DELETE CASCADE
);

CREATE INDEX idx_profile_stack_order ON profile_stack_items (profile_id, display_order);

CREATE TABLE experiences (
    id UUID PRIMARY KEY,
    title VARCHAR(140) NOT NULL,
    organization VARCHAR(140) NOT NULL,
    experience_type VARCHAR(32) NOT NULL,
    location VARCHAR(120),
    start_date TIMESTAMPTZ NOT NULL,
    end_date TIMESTAMPTZ,
    is_current BOOLEAN NOT NULL DEFAULT FALSE,
    description TEXT NOT NULL,
    highlights TEXT,
    display_order INT NOT NULL DEFAULT 0,
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_experiences_active_order ON experiences (is_deleted, display_order, start_date DESC);

CREATE TABLE projects (
    id UUID PRIMARY KEY,
    title VARCHAR(160) NOT NULL,
    slug VARCHAR(180) NOT NULL,
    summary VARCHAR(500) NOT NULL,
    problem_statement TEXT NOT NULL,
    architecture_decisions TEXT NOT NULL,
    trade_offs TEXT NOT NULL,
    status VARCHAR(32) NOT NULL,
    featured BOOLEAN NOT NULL DEFAULT FALSE,
    is_published BOOLEAN NOT NULL DEFAULT FALSE,
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    cover_image_url VARCHAR(500),
    live_url VARCHAR(500),
    repository_url VARCHAR(500),
    is_repository_private BOOLEAN NOT NULL DEFAULT FALSE,
    repository_note VARCHAR(300),
    display_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_projects_slug UNIQUE (slug)
);

CREATE INDEX idx_projects_public_order ON projects (is_deleted, is_published, featured DESC, display_order ASC);

CREATE TABLE project_tags (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL,
    name VARCHAR(60) NOT NULL,
    display_order INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_project_tags_project FOREIGN KEY (project_id)
        REFERENCES projects (id) ON DELETE CASCADE
);

CREATE INDEX idx_project_tags_project ON project_tags (project_id, display_order);

CREATE TABLE project_media (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    caption VARCHAR(240),
    display_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_project_media_project FOREIGN KEY (project_id)
        REFERENCES projects (id) ON DELETE CASCADE
);

CREATE INDEX idx_project_media_project ON project_media (project_id, display_order);

CREATE TABLE contact_messages (
    id UUID PRIMARY KEY,
    sender_name VARCHAR(120) NOT NULL,
    sender_email VARCHAR(160) NOT NULL,
    subject VARCHAR(180) NOT NULL,
    message TEXT NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    email_notification_status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMPTZ NOT NULL,
    read_at TIMESTAMPTZ
);

CREATE INDEX idx_contact_messages_created ON contact_messages (created_at DESC);
