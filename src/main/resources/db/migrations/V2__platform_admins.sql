-- Adds global administrator membership to an existing Workline database.
-- Safe to run more than once.
CREATE TABLE IF NOT EXISTS hiring.platform_admins (
    user_id bigint PRIMARY KEY REFERENCES hiring.users(id) ON DELETE CASCADE,
    created_at timestamptz NOT NULL DEFAULT now()
);
