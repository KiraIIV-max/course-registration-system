# =========================
# Stage 1: Build
# =========================

FROM eclipse-temurin:25-jdk@sha256:ce2ef9d2d67a68de5e196d4de9d743327c44a10b57fe02ec39f572c652cacfd3 AS builder

WORKDIR /app

COPY .mvn .mvn
COPY mvnw .
COPY pom.xml .

# Fix Windows line endings
RUN sed -i 's/\r$//' mvnw \
    && sed -i 's/\r$//' .mvn/wrapper/maven-wrapper.properties \
    && chmod +x mvnw

# Download Maven dependencies
RUN ./mvnw -B dependency:go-offline

COPY src src

# Build application
RUN ./mvnw -B clean package -DskipTests


# =========================
# Stage 2: Runtime
# =========================

FROM eclipse-temurin:25-jre@sha256:4ed132f6832e9804b123e89a849a7b4502756ae64a4ee08ebab939d9d5d0a9fa

WORKDIR /app

# Install health check utility
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

COPY --from=builder /app/target/*.jar app.jar

# Non-root user
RUN groupadd --system spring \
    && useradd --system --gid spring spring \
    && chown spring:spring /app/app.jar

USER spring

EXPOSE 8081

HEALTHCHECK --interval=10s --timeout=5s --start-period=40s --retries=5 \
    CMD curl -fsS http://localhost:8081/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]