# PostBoard

A small CRUD app for posts — built to learn the full request path without extra moving parts.

- **Create / read / update / delete** your own posts
- **Sign up / log in / log out** — BCrypt hashed passwords, session cookie
- **Continue as guest** — one click, no username or password
- **Profile page** for the optional details (email, gender, location, bio)
- **My posts** — everything you wrote, anonymous ones included
- **Post anonymously** — readers see “Anonymous”, you keep the edit button
- **Dark mode** — header toggle, remembered, follows the system theme first
- **Search** by title, author or text
- **Like** a post (tiny `fetch` call, no page reload)
- Validation messages next to the field, flash toasts, delete confirmation
- Responsive card layout, server-rendered HTML

The original `SayyadVazeer/dockerwebapp` (branch `master`) was a Spring MVC 4 app with
RabbitMQ, Elasticsearch, Memcached and MySQL. This project keeps the useful idea —
"a web app in Docker with a database" — and drops everything else: **only two containers**.

## Stack

| Piece | Choice |
| --- | --- |
| Language | Java 21 (LTS) |
| Framework | Spring Boot 4.1.3 (Spring Framework 7, Jakarta EE) |
| View layer | Thymeleaf (server-rendered HTML, no Node build) |
| Persistence | Spring Data JPA / Hibernate 7 |
| Auth | Spring Security (form login, BCrypt, sessions) |
| Database | PostgreSQL 18 |
| Migrations | Flyway (plain SQL) |
| Containers | Docker + Docker Compose: `app` and `db` |

## Run it

```bash
docker compose up --build
```

There are two Dockerfiles, one per container, matching the folder layout of the original
project:

- `Docker-app/Dockerfile` builds the jar in a Maven + JDK 21 stage, then copies only that jar
  onto a JRE 21 Alpine image (`COPY --chown`, so ownership costs no extra layer) and runs it
  as a non-root user. Built image: ~132 MB.
- `Docker-db/Dockerfile` exists to pin the database version in one place. The official
  `postgres:18-alpine` image already declares the data volume (`/var/lib/postgresql`) and
  port 5432 and already runs in UTC, so the file adds nothing on top of `FROM`. The schema
  is Flyway's job, not the image's.

Building them by hand, without compose:

```bash
docker build -f Docker-app/Dockerfile -t postboard-app .
docker build -t postboard-db Docker-db
```

Open <http://localhost:8080> — the database is created and seeded by Flyway on first start.

Useful commands:

```bash
docker compose logs -f app        # follow app logs
docker compose ps                 # container + health status
docker compose exec db psql -U postboard -d postboard   # poke the database
docker compose down               # stop (data is kept in the named volume)
docker compose down -v            # stop and delete the data
```

The DB is published on `localhost:5432` (user/password/db: `postboard`), so you can also
connect with DBeaver or `psql` from your machine. Remove the `ports` entry under `db` in
`compose.yaml` if you do not want that.

### Run without Docker

You need a JDK 21+ and Maven, plus a PostgreSQL reachable with the default credentials:

```bash
mvn spring-boot:run
```

Override `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` (see `src/main/resources/application.yml`).

## Routes

| Method | Path | What it does |
| --- | --- | --- |
| GET | `/signup` | Create an account (username + password) |
| POST | `/signup` | Register, then log in |
| GET | `/login` | Log in form (`?error`, `?logout`) |
| POST | `/login` | Handled by Spring Security |
| POST | `/guest` | Create a throwaway guest account and sign in |
| POST | `/logout` | Log out |
| GET | `/profile` | Your details (needs login) |
| POST | `/profile` | Save email, gender, location, bio |
| GET | `/posts` | List + search (`?q=`) + pagination (`?page=`) |
| GET | `/posts/mine` | Your own posts (needs login) |
| GET | `/posts/new` | New post form (needs login) |
| POST | `/posts` | Create (needs login) |
| GET | `/posts/{id}` | Read one post |
| GET | `/posts/{id}/edit` | Edit form (author only) |
| POST | `/posts/{id}` | Update (author only) |
| POST | `/posts/{id}/delete` | Delete (author only) |
| POST | `/api/posts/{id}/like` | JSON like counter |
| GET | `/actuator/health` | Health check used by compose |

## Accounts

Signup asks for a **username and a password only** — email, gender, location and bio are
optional and live on `/profile`, so nobody has to hand over an email to try the app. The
rules follow the original app: username 6–32 characters, password 8+ characters, matching
confirmation, unique username, BCrypt hash with strength 11. Signing up logs you in straight
away; the session id lives in an `HttpOnly` cookie (`JSESSIONID`).

**Continue as guest** (on the login page) creates a real account with a random username and
a random password nobody knows, signs you in, and shows you as “Guest”. You can post, like
and edit your own posts, but that account cannot be logged into again — it is a one-visit
sandbox.

| Who | Can do |
| --- | --- |
| Visitor | browse, search, open a post, like it |
| Logged in / guest | all of the above, plus create posts, edit the profile |
| Author | edit and delete **their own** posts (anyone else gets a 403) |

The five sample posts come from Flyway with no owner, so nobody can edit them.
Create an account and write your own to see the full flow.

### Anonymous posts

Ticking **Post anonymously** stores your real account in `posts.author_id` (so “My posts”,
editing and deleting keep working) but saves the visible author as `Anonymous` and sets
`is_anonymous`. Because the username is never written into the post text, search by author
cannot leak it either.

Spring Security protects writes; CSRF protection stays on. Thymeleaf adds the hidden
`_csrf` field to every form, and `static/js/app.js` sends the token in a header for the
like button (the token is rendered into two `<meta>` tags in `fragments.html`).

## Layout

```
compose.yaml                     # app + db, each built from its own folder
Docker-app/Dockerfile            # Maven build stage -> JRE 21 runtime
Docker-db/Dockerfile             # pins postgres:18-alpine
src/main/java/com/example/postboard/
  PostBoardApplication.java
  post/  Post.java               # entity + small view helpers
         PostForm.java           # form object with validation
         PostRepository.java     # Spring Data query methods
         PostService.java        # business logic, @Transactional
         PostNotFoundException.java
         PostNotOwnedException.java  # 403 when you edit someone else's post
  user/  AppUser.java            # account + profile entity (users table)
         AppUserRepository.java
         SignupForm.java         # signup validation rules
         ProfileForm.java        # profile fields (all optional)
         AccountService.java     # signup, guests, profile, BCrypt hashing
  security/ SecurityConfig.java   # form login, logout, URL rules, BCrypt bean
         CurrentUser.java       # Authentication -> AppUser
  web/   PostController.java     # pages (MVC) including /posts/mine
         PostLikeController.java # JSON like endpoint
         AuthController.java     # /login, /signup, /guest
         ProfileController.java  # /profile
         CurrentUserAdvice.java  # adds ${currentUser} to every page
src/main/resources/
  application.yml
  db/migration/                  # Flyway: V1 schema, V2 sample posts, V3 users, V4 profile/guest/anonymous
  templates/                     # Thymeleaf pages + shared fragments
  static/css/app.css             # all styling, no framework
  static/js/app.js               # likes, dialog, counters, toast
```

## Where the CRUD happens

A create request walks this path:

1. `post-form.html` posts to `POST /posts`
2. `PostController#create` binds and validates `PostForm`
3. `PostService#create` copies the form onto a `Post`
4. `PostRepository#save` issues the `INSERT`
5. The controller redirects to `/posts/{id}` (POST → redirect → GET, so refresh is safe)

Update is the same minus `save()`: the entity is managed inside `@Transactional`, so
Hibernate flushes the changed fields. Delete fetches then removes.

## Next steps to practise

Pick one at a time, finish it, then pick the next:

- Add a `published` flag and hide drafts from the list
- Add tags (second table + many-to-many)
- Add a sort selector (newest / most liked)
- Add comments (a second table pointing at `posts.id`)
- Add an avatar upload (needs a file store, which is a third service)

## Notes

- The database password in `compose.yaml` is a local learning default — move it to a
  secret or an untracked `.env` before this ever runs somewhere real.
- Schema changes go in a **new** Flyway file (`V4__...sql`). Never edit a migration that
  has already been applied.
- Anyone can self-register — fine for learning, not for a real site. Add email verification
  or an invite step before this faces the internet.
- `spring.jpa.hibernate.ddl-auto` is `none` on purpose: Flyway owns the schema.
