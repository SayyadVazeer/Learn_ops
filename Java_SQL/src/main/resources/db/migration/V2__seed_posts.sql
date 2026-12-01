INSERT INTO posts (title, author, content, likes, created_at, updated_at) VALUES
('Why this app has only two containers',
 'Sayyad Vazeer',
 $body$Every extra container is another thing that can fail, another log to read, another port to remember.

This app keeps it deliberately small:

- app: Spring Boot serving HTML with Thymeleaf
- db: PostgreSQL holding the posts

That is the whole system. No queue, no cache, no search cluster. Learn the full request path first: browser, controller, service, repository, SQL, response.
$body$,
 12, now() - interval '5 days', now() - interval '5 days'),

('A post is just one table',
 'Priya',
 $body$The schema is small enough to hold in your head:

CREATE TABLE posts (
    id         BIGSERIAL PRIMARY KEY,
    title      VARCHAR(160) NOT NULL,
    author     VARCHAR(80)  NOT NULL,
    content    TEXT         NOT NULL,
    likes      INTEGER      NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ  NOT NULL,
    updated_at TIMESTAMPTZ  NOT NULL
);

Every screen in the app is a different view of those rows. The list is a SELECT with a sort, the detail page is a SELECT by id, and the form writes one row.
$body$,
 7, now() - interval '3 days', now() - interval '3 days'),

('Flyway keeps the schema honest',
 'Anonymous',
 $body$Hibernate could create tables for you with ddl-auto, but then the database has no history. You never know which change happened when, and production drifts away from your laptop.

Instead the schema lives in src/main/resources/db/migration as numbered SQL files:

- V1__create_posts.sql
- V2__seed_posts.sql

Flyway runs the ones the database has not seen yet, records them in flyway_schema_history, and refuses to start if a file changes after it was applied. Small habit, huge payoff.
$body$,
 3, now() - interval '2 days', now() - interval '1 day'),

('Small UX details that make a CRUD app feel finished',
 'Sayyad Vazeer',
 $body$The difference between a demo and something people enjoy using is rarely a big feature:

- Validation messages appear next to the field, not in a popup
- Every write redirects back to a page, so refreshing does not resubmit
- Deleting asks first, then confirms what happened
- Empty states explain what to do next
- The mobile layout keeps buttons in thumb reach

None of that needs a framework. A little care in the templates and one CSS file go a long way.
$body$,
 9, now() - interval '1 day', now() - interval '1 day'),

('Reading list for the next step',
 'Priya',
 $body$After you can create, read, update and delete a post comfortably, try one change at a time:

1. Add a published / draft flag and hide drafts from the list.
2. Add tags as a second table and a many-to-many relation.
3. Add pagination sizes and a sort selector.
4. Add Spring Security so only the author can edit their own post.

Pick one, finish it, then pick the next. That is how the pieces stick.
$body$,
 5, now() - interval '6 hours', now() - interval '6 hours');
