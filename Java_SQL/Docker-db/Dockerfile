# PostBoard database image.
#
# Build it from this folder:
#   docker build -t postboard-db Docker-db
# Compose does this for you (see compose.yaml at the repo root).
#
# This file only pins the version. The official image already declares the data
# volume (/var/lib/postgresql) and port 5432, and it already runs in UTC, so
# repeating those here would be noise. The schema belongs to Flyway
# (src/main/resources/db/migration).
#
# If a database-level setting is ever needed, add a .sql file here and
# `COPY db-init/ /docker-entrypoint-initdb.d/` — those scripts run once, when
# Postgres creates an empty data volume.

FROM postgres:18-alpine
