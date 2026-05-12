# Build stage
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /app

# Copy Maven files
COPY pom.xml .
RUN mvn dependency:download-sources dependency:download-javadocs

# Copy source code
COPY src ./src

# Build application
RUN mvn clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Create non-root user for security
RUN addgroup -g 1001 appuser && adduser -D -u 1001 -G appuser appuser

# Copy JAR from builder
COPY --from=builder /app/target/*.jar app.jar

# Create uploads directory with proper permissions
RUN mkdir -p /app/uploads && chown -R appuser:appuser /app

# Switch to non-root user
USER appuser

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1

# Expose port
EXPOSE 8080

# Run application with production profile
ENTRYPOINT ["java", "-XX:+UseG1GC", "-XX:MaxRAMPercentage=75.0", \
            "-Dspring.profiles.active=prod", \
            "-jar", "app.jar"]

# Environment variables should be set at runtime:
# docker run -e SPRING_PROFILES_ACTIVE=prod \
#            -e DB_URL=... \
#            -e DB_USERNAME=... \
#            -e DB_PASSWORD=... \
#            -e JWT_SECRET=... \
#            -e MAIL_USERNAME=... \
#            -e MAIL_PASSWORD=... \
#            -e ADMIN_EMAIL=... \
#            -e ALLOWED_ORIGINS=... \
#            image-name

