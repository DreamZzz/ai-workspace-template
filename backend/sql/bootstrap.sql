-- QuickStart Template baseline schema

CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    display_name VARCHAR(50),
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(20) UNIQUE,
    password VARCHAR(120) NOT NULL,
    avatar_url VARCHAR(255),
    bio VARCHAR(200),
    gender VARCHAR(20),
    birthday DATE,
    region VARCHAR(100),
    failed_login_attempts INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS workspaces (
    id BIGSERIAL PRIMARY KEY,
    slug VARCHAR(80) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(240),
    personal BOOLEAN NOT NULL DEFAULT TRUE,
    owner_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS workspace_sessions (
    id BIGSERIAL PRIMARY KEY,
    workspace_id BIGINT NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    owner_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title VARCHAR(160) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    last_entry_preview VARCHAR(240),
    last_activity_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS session_entries (
    id BIGSERIAL PRIMARY KEY,
    session_id BIGINT NOT NULL REFERENCES workspace_sessions(id) ON DELETE CASCADE,
    role VARCHAR(40) NOT NULL,
    content TEXT NOT NULL,
    metadata_json TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS workflow_runs (
    id BIGSERIAL PRIMARY KEY,
    workspace_id BIGINT NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    session_id BIGINT NOT NULL REFERENCES workspace_sessions(id) ON DELETE CASCADE,
    owner_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    workflow_type VARCHAR(80) NOT NULL,
    status VARCHAR(32) NOT NULL,
    input_json TEXT,
    summary TEXT,
    error_message TEXT,
    execution_mode VARCHAR(32) NOT NULL DEFAULT 'INLINE',
    task_state VARCHAR(32),
    request_id VARCHAR(80),
    current_phase VARCHAR(80),
    blocking_reason VARCHAR(80),
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS workflow_events (
    id BIGSERIAL PRIMARY KEY,
    run_id BIGINT NOT NULL REFERENCES workflow_runs(id) ON DELETE CASCADE,
    type VARCHAR(48) NOT NULL,
    step VARCHAR(80),
    status VARCHAR(32) NOT NULL,
    message TEXT,
    delta_json TEXT,
    output_json TEXT,
    request_id VARCHAR(80),
    phase VARCHAR(80),
    task_state VARCHAR(32),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS workflow_tasks (
    id BIGSERIAL PRIMARY KEY,
    run_id BIGINT NOT NULL REFERENCES workflow_runs(id) ON DELETE CASCADE,
    task_type VARCHAR(80) NOT NULL,
    provider_name VARCHAR(80) NOT NULL,
    task_state VARCHAR(32) NOT NULL,
    external_task_id VARCHAR(120),
    request_id VARCHAR(80),
    phase VARCHAR(80),
    attempt_count INTEGER NOT NULL DEFAULT 0,
    last_polled_at TIMESTAMP,
    error_message TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS artifacts (
    id BIGSERIAL PRIMARY KEY,
    workspace_id BIGINT NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    session_id BIGINT REFERENCES workspace_sessions(id) ON DELETE SET NULL,
    run_id BIGINT REFERENCES workflow_runs(id) ON DELETE SET NULL,
    name VARCHAR(120) NOT NULL,
    artifact_type VARCHAR(64) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'READY',
    storage_provider VARCHAR(32) NOT NULL DEFAULT 'local',
    content_mode VARCHAR(32) NOT NULL DEFAULT 'INLINE',
    storage_key VARCHAR(255),
    url VARCHAR(255),
    content TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS knowledge_sources (
    id BIGSERIAL PRIMARY KEY,
    workspace_id BIGINT NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title VARCHAR(120) NOT NULL,
    source_type VARCHAR(32) NOT NULL DEFAULT 'TEXT',
    ingest_status VARCHAR(32) NOT NULL DEFAULT 'READY',
    raw_content TEXT NOT NULL,
    chunk_count INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS knowledge_chunks (
    id BIGSERIAL PRIMARY KEY,
    source_id BIGINT NOT NULL REFERENCES knowledge_sources(id) ON DELETE CASCADE,
    chunk_index INTEGER NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS workspace_entitlements (
    id BIGSERIAL PRIMARY KEY,
    workspace_id BIGINT NOT NULL UNIQUE REFERENCES workspaces(id) ON DELETE CASCADE,
    daily_quota INTEGER NOT NULL DEFAULT 10,
    credit_balance INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS workspace_daily_usage (
    id BIGSERIAL PRIMARY KEY,
    workspace_id BIGINT NOT NULL REFERENCES workspaces(id) ON DELETE CASCADE,
    usage_date DATE NOT NULL,
    used_count INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (workspace_id, usage_date)
);

ALTER TABLE IF EXISTS artifacts
    ADD COLUMN IF NOT EXISTS storage_provider VARCHAR(32);

ALTER TABLE IF EXISTS artifacts
    ADD COLUMN IF NOT EXISTS content_mode VARCHAR(32);

UPDATE artifacts
SET storage_provider = 'local'
WHERE storage_provider IS NULL OR storage_provider = '';

UPDATE artifacts
SET content_mode = 'INLINE'
WHERE content_mode IS NULL OR content_mode = '';

ALTER TABLE IF EXISTS artifacts
    ALTER COLUMN storage_provider SET DEFAULT 'local';

ALTER TABLE IF EXISTS artifacts
    ALTER COLUMN content_mode SET DEFAULT 'INLINE';

ALTER TABLE IF EXISTS artifacts
    ALTER COLUMN storage_provider SET NOT NULL;

ALTER TABLE IF EXISTS artifacts
    ALTER COLUMN content_mode SET NOT NULL;

ALTER TABLE IF EXISTS workflow_runs
    ADD COLUMN IF NOT EXISTS execution_mode VARCHAR(32);
ALTER TABLE IF EXISTS workflow_runs
    ADD COLUMN IF NOT EXISTS task_state VARCHAR(32);
ALTER TABLE IF EXISTS workflow_runs
    ADD COLUMN IF NOT EXISTS request_id VARCHAR(80);
ALTER TABLE IF EXISTS workflow_runs
    ADD COLUMN IF NOT EXISTS current_phase VARCHAR(80);
ALTER TABLE IF EXISTS workflow_runs
    ADD COLUMN IF NOT EXISTS blocking_reason VARCHAR(80);
UPDATE workflow_runs
SET execution_mode = 'INLINE'
WHERE execution_mode IS NULL OR execution_mode = '';
ALTER TABLE IF EXISTS workflow_runs
    ALTER COLUMN execution_mode SET DEFAULT 'INLINE';
ALTER TABLE IF EXISTS workflow_runs
    ALTER COLUMN execution_mode SET NOT NULL;

ALTER TABLE IF EXISTS workflow_events
    ADD COLUMN IF NOT EXISTS request_id VARCHAR(80);
ALTER TABLE IF EXISTS workflow_events
    ADD COLUMN IF NOT EXISTS phase VARCHAR(80);
ALTER TABLE IF EXISTS workflow_events
    ADD COLUMN IF NOT EXISTS task_state VARCHAR(32);

CREATE INDEX IF NOT EXISTS idx_workspaces_owner_id ON workspaces(owner_id);
CREATE INDEX IF NOT EXISTS idx_sessions_owner_id ON workspace_sessions(owner_id);
CREATE INDEX IF NOT EXISTS idx_sessions_workspace_id ON workspace_sessions(workspace_id);
CREATE INDEX IF NOT EXISTS idx_session_entries_session_id ON session_entries(session_id);
CREATE INDEX IF NOT EXISTS idx_workflow_runs_owner_id ON workflow_runs(owner_id);
CREATE INDEX IF NOT EXISTS idx_workflow_runs_session_id ON workflow_runs(session_id);
CREATE INDEX IF NOT EXISTS idx_workflow_events_run_id ON workflow_events(run_id);
CREATE INDEX IF NOT EXISTS idx_workflow_tasks_run_id ON workflow_tasks(run_id);
CREATE INDEX IF NOT EXISTS idx_workflow_tasks_state ON workflow_tasks(task_state);
CREATE INDEX IF NOT EXISTS idx_artifacts_workspace_id ON artifacts(workspace_id);
CREATE INDEX IF NOT EXISTS idx_artifacts_run_id ON artifacts(run_id);
CREATE INDEX IF NOT EXISTS idx_knowledge_sources_workspace_id ON knowledge_sources(workspace_id);
CREATE INDEX IF NOT EXISTS idx_knowledge_chunks_source_id ON knowledge_chunks(source_id);
CREATE INDEX IF NOT EXISTS idx_workspace_entitlements_workspace_id ON workspace_entitlements(workspace_id);
CREATE INDEX IF NOT EXISTS idx_workspace_daily_usage_workspace_id ON workspace_daily_usage(workspace_id);
