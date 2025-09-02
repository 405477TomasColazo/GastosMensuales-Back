# Multi-stage build
FROM maven:3.9-eclipse-temurin-21-alpine AS build

WORKDIR /app

# Copy pom.xml first for better Docker layer caching
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build
COPY src ./src
RUN mvn clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Install curl for health checks (before switching to non-root user)
RUN apk add --no-cache curl

# Create non-root user for security (Alpine Linux compatible)
RUN addgroup -S spring && adduser -S spring -G spring

# Copy the built JAR from build stage
COPY --from=build /app/target/*.jar app.jar

# Change ownership to spring user
RUN chown spring:spring app.jar

# Environment variables for debugging
ENV DEBUG_MODE=false
ENV DEBUG_PORT=5005
ENV DEBUG_SUSPEND=n

# Expose application and debug ports
EXPOSE 8080 5005

# Switch to non-root user
USER spring

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/api/actuator/health || exit 1

# Entry point with conditional debugging
ENTRYPOINT ["sh", "-c", \
    "if [ \"$DEBUG_MODE\" = \"true\" ]; then \
        echo 'Starting application with debugging enabled on port $DEBUG_PORT'; \
        java -agentlib:jdwp=transport=dt_socket,server=y,suspend=$DEBUG_SUSPEND,address=0.0.0.0:$DEBUG_PORT -jar app.jar; \
    else \
        echo 'Starting application in normal mode'; \
        java -jar app.jar; \
    fi"]