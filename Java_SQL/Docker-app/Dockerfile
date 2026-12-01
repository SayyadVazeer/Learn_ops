# PostBoard app image.
#
# Build it from the project root, because the source lives there:
#   docker build -f Docker-app/Dockerfile -t postboard-app .
# Compose does this for you (see compose.yaml at the repo root).

# ---------- stage 1: build the jar ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

# Dependencies first: this layer stays cached until pom.xml changes.
COPY pom.xml ./
RUN mvn -B -q -DskipTests dependency:go-offline

# Then the code.
COPY src ./src
RUN mvn -B -q -DskipTests package

# ---------- stage 2: run it ----------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Non-root user. --chown on the COPY sets the owner while the layer is written;
# a separate `RUN chown -R` would copy the whole jar again (+60 MB).
RUN addgroup -S app && adduser -S app -G app
COPY --from=build --chown=app:app /build/target/postboard-1.0.0.jar app.jar

USER app
EXPOSE 8080

# MaxRAMPercentage lets the JVM respect the container memory limit.
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
