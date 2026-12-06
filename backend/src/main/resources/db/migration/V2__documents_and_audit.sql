CREATE TABLE financial_documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    file_name VARCHAR(255) NOT NULL,
    storage_key UUID NOT NULL UNIQUE,
    content_type VARCHAR(80) NOT NULL,
    file_size BIGINT NOT NULL CHECK (file_size > 0),
    file_hash CHAR(64) NOT NULL,
    category VARCHAR(30) NOT NULL,
    financial_year VARCHAR(7),
    notes VARCHAR(1000),
    expires_on DATE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE(user_id, file_hash)
);
CREATE INDEX idx_documents_user_category ON financial_documents(user_id, category);

CREATE TABLE audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    action VARCHAR(40) NOT NULL,
    resource_type VARCHAR(40) NOT NULL,
    resource_id UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_audit_user_time ON audit_logs(user_id, created_at DESC);

ALTER TABLE notifications ADD COLUMN fingerprint CHAR(64);
CREATE UNIQUE INDEX idx_notifications_dedup ON notifications(user_id, fingerprint) WHERE fingerprint IS NOT NULL;
