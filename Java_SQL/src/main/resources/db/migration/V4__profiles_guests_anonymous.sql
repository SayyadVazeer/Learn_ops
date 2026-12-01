-- Profile fields and anonymous posts.

-- Email is now optional and lives in the profile, not in signup.
ALTER TABLE users ALTER COLUMN email DROP NOT NULL;
ALTER TABLE users ADD COLUMN gender VARCHAR(20);
ALTER TABLE users ADD COLUMN bio VARCHAR(500);
ALTER TABLE users ADD COLUMN location VARCHAR(80);

-- "Continue as guest" creates a throwaway account per visit.
ALTER TABLE users ADD COLUMN guest BOOLEAN NOT NULL DEFAULT false;

-- Anonymous posts keep their real author in author_id (for "my posts" and
-- ownership) but show "Anonymous" to everyone else.
ALTER TABLE posts ADD COLUMN is_anonymous BOOLEAN NOT NULL DEFAULT false;
