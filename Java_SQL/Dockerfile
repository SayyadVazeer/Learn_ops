# PostBoard runtime image.
#
# Maven builds the jar outside Docker (in Jenkins), and this file only wraps it,
# so the image build needs no JDK, no Maven and no source tree:
#
#   mvn -B clean package                            # build step
#   docker build -t sayyadvazeer/postboard:app .    # package step
#
# `target/*.jar` is the executable Spring Boot jar that `mvn package` produces.

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Non-root user. --chown sets ownership while the layer is written, so the jar
# is not copied a second time into a separate chown layer.
RUN addgroup -S app && adduser -S app -G app
COPY --chown=app:app target/*.jar app.jar

USER app
EXPOSE 8080

# MaxRAMPercentage lets the JVM respect the container memory limit.
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
