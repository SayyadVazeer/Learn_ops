-- Accounts: username + email + BCrypt hash, never a plain password.
CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    username      VARCHAR(32)  NOT NULL,
    email         VARCHAR(120) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL DEFAULT 'ROLE_USER',
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- Case-insensitive uniqueness, so "Priya" and "priya" cannot both sign up.
CREATE UNIQUE INDEX ux_users_username ON users (lower(username));
CREATE UNIQUE INDEX ux_users_email ON users (lower(email));

-- Which account wrote a post. The sample posts from V2 keep author_id NULL:
-- nobody can edit them, and their names stay as they were.
ALTER TABLE posts ADD COLUMN author_id BIGINT REFERENCES users (id) ON DELETE SET NULL;

CREATE INDEX idx_posts_author_id ON posts (author_id);
