CREATE TABLE posts (
    id         BIGSERIAL PRIMARY KEY,
    title      VARCHAR(160) NOT NULL,
    author     VARCHAR(80)  NOT NULL,
    content    TEXT         NOT NULL,
    likes      INTEGER      NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_posts_created_at ON posts (created_at DESC);
