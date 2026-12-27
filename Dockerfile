# ============================================================
# Multi-stage Dockerfile for Flash Ride Spring Boot Backend
# Optimized for Render Free Web Service (512 MB RAM container)
# ============================================================

# Stage 1: Build production JAR (PostgreSQL only; H2 excluded)
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app

# Retry helper handles Maven Central HTTP 429 rate limits on shared cloud IPs
# with increasing delays (10s, 20s, 40s, 60s) and official mirror fallback.
COPY docker/maven-mirror-settings.xml /tmp/maven-mirror-settings.xml
COPY docker/mvn-retry.sh /usr/local/bin/mvn-retry
RUN chmod +x /usr/local/bin/mvn-retry

COPY pom.xml .
RUN mvn-retry dependency:go-offline

COPY src ./src
RUN mvn-retry -DskipTests clean package

# Stage 2: Minimal non-root Java 21 runtime
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S flashride && adduser -S flashride -G flashride
COPY --from=build --chown=flashride:flashride /app/target/FlashRide-*.jar app.jar

USER flashride

ENV SPRING_PROFILES_ACTIVE=prod
ENV PORT=8080
ENV JAVA_OPTS="-XX:MaxRAMPercentage=70.0 -XX:+UseSerialGC -Xss512k -Djava.security.egd=file:/dev/./urandom"

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
  CMD wget -qO- "http://127.0.0.1:${PORT}/health" || exit 1

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
