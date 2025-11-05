-- Initial schema for repository onboarding

-- Create extension for UUID generation
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Main table for onboarded repositories
CREATE TABLE onboarded_repositories (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    repository_url VARCHAR(255) NOT NULL,
    repository_name VARCHAR(100) NOT NULL,
    repository_owner VARCHAR(39) NOT NULL,
    default_branch VARCHAR(100) DEFAULT 'main',
    access_token TEXT NOT NULL,
    webhook_secret TEXT,
    enabled BOOLEAN NOT NULL DEFAULT true,
    notification_enabled BOOLEAN NOT NULL DEFAULT true,
    analysis_depth VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    description TEXT,
    team_id VARCHAR(100),
    primary_contact VARCHAR(255),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    last_sync_at TIMESTAMP WITH TIME ZONE,
    
    CONSTRAINT unique_repository UNIQUE (repository_owner, repository_name),
    CONSTRAINT valid_url CHECK (repository_url ~ '^https://github\.com/[a-zA-Z0-9-]+/[a-zA-Z0-9._-]+$'),
    CONSTRAINT valid_name CHECK (repository_name ~ '^[a-zA-Z0-9._-]+$'),
    CONSTRAINT valid_owner CHECK (repository_owner ~ '^[a-zA-Z0-9-]+$'),
    CONSTRAINT valid_status CHECK (status IN ('PENDING', 'ACTIVE', 'INACTIVE', 'FAILED')),
    CONSTRAINT valid_analysis_depth CHECK (analysis_depth IN ('SHALLOW', 'MEDIUM', 'DEEP')),
    CONSTRAINT valid_email CHECK (primary_contact IS NULL OR primary_contact ~ '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$')
);

-- Table for repository tags
CREATE TABLE repository_tags (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    repository_id UUID NOT NULL REFERENCES onboarded_repositories(id) ON DELETE CASCADE,
    tag VARCHAR(50) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT unique_repository_tag UNIQUE (repository_id, tag)
);

-- Table for tracking repository synchronization history
CREATE TABLE repository_sync_history (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    repository_id UUID NOT NULL REFERENCES onboarded_repositories(id) ON DELETE CASCADE,
    sync_started_at TIMESTAMP WITH TIME ZONE NOT NULL,
    sync_completed_at TIMESTAMP WITH TIME ZONE,
    status VARCHAR(20) NOT NULL,
    error_message TEXT,
    metadata JSONB,
    
    CONSTRAINT valid_sync_status CHECK (status IN ('IN_PROGRESS', 'SUCCESS', 'FAILED'))
);

-- Indexes for performance
CREATE INDEX idx_repositories_owner ON onboarded_repositories(repository_owner);
CREATE INDEX idx_repositories_name ON onboarded_repositories(repository_name);
CREATE INDEX idx_repositories_status ON onboarded_repositories(status);
CREATE INDEX idx_repositories_enabled ON onboarded_repositories(enabled);
CREATE INDEX idx_repositories_created_at ON onboarded_repositories(created_at);
CREATE INDEX idx_tags_repository_id ON repository_tags(repository_id);
CREATE INDEX idx_tags_tag ON repository_tags(tag);
CREATE INDEX idx_sync_history_repository_id ON repository_sync_history(repository_id);
CREATE INDEX idx_sync_history_started_at ON repository_sync_history(sync_started_at);

-- Function to automatically update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Trigger to update updated_at on onboarded_repositories
CREATE TRIGGER update_onboarded_repositories_updated_at
    BEFORE UPDATE ON onboarded_repositories
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();
