# Deployment Guide

## Prerequisites

- Docker (for containerized deployment)
- AWS CLI configured with appropriate credentials
- AWS Secrets Manager with secrets created
- PostgreSQL database (managed or self-hosted)
- SMTP service (Gmail or AWS SES)

## Environment Variables Setup

### Development Deployment

1. **Create `.env` file**
   ```bash
   cp .env.example .env
   ```

2. **Update with local values**
   ```env
   SPRING_PROFILES_ACTIVE=dev
   DB_URL=jdbc:postgresql://localhost:5433/mails
   DB_USERNAME=postgres
   DB_PASSWORD=local_dev_password
   MAIL_USERNAME=your-test-email@gmail.com
   MAIL_PASSWORD=your_app_specific_password
   ADMIN_EMAIL=admin@example.com
   JWT_SECRET=your_base64_encoded_secret
   ALLOWED_ORIGINS=http://localhost:5173
   ```

3. **Start dependencies with Docker Compose**
   ```bash
   docker-compose up -d
   ```

4. **Run application**
   ```bash
   # Java Backend
   mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
   
   # React Frontend (in separate terminal)
   npm install
   npm run dev
   ```

## Production Deployment

### Option 1: AWS ECS with Secrets Manager

#### Step 1: Create Secrets in AWS Secrets Manager

```bash
# Create database secret
aws secretsmanager create-secret \
  --name email-management/db \
  --secret-string '{
    "url": "jdbc:postgresql://prod-db.xxx.rds.amazonaws.com:5432/mails",
    "username": "dbuser",
    "password": "secure_password"
  }'

# Create application secret
aws secretsmanager create-secret \
  --name email-management/app \
  --secret-string '{
    "jwt_secret": "base64_encoded_secret",
    "mail_username": "smtp-user@gmail.com",
    "mail_password": "app_specific_password",
    "admin_email": "admin@company.com"
  }'
```

#### Step 2: Create ECS Task Definition

Create `task-definition.json`:

```json
{
  "family": "email-management",
  "networkMode": "awsvpc",
  "requiresCompatibilities": ["FARGATE"],
  "cpu": "512",
  "memory": "1024",
  "containerDefinitions": [
    {
      "name": "email-management",
      "image": "your-ecr-account.dkr.ecr.region.amazonaws.com/email-management:latest",
      "portMappings": [
        {
          "containerPort": 8080,
          "protocol": "tcp"
        }
      ],
      "environment": [
        {
          "name": "SPRING_PROFILES_ACTIVE",
          "value": "prod"
        },
        {
          "name": "ALLOWED_ORIGINS",
          "value": "https://your-frontend-domain.com"
        }
      ],
      "secrets": [
        {
          "name": "DB_URL",
          "valueFrom": "arn:aws:secretsmanager:region:account:secret:email-management/db:url::"
        },
        {
          "name": "DB_USERNAME",
          "valueFrom": "arn:aws:secretsmanager:region:account:secret:email-management/db:username::"
        },
        {
          "name": "DB_PASSWORD",
          "valueFrom": "arn:aws:secretsmanager:region:account:secret:email-management/db:password::"
        },
        {
          "name": "JWT_SECRET",
          "valueFrom": "arn:aws:secretsmanager:region:account:secret:email-management/app:jwt_secret::"
        },
        {
          "name": "MAIL_USERNAME",
          "valueFrom": "arn:aws:secretsmanager:region:account:secret:email-management/app:mail_username::"
        },
        {
          "name": "MAIL_PASSWORD",
          "valueFrom": "arn:aws:secretsmanager:region:account:secret:email-management/app:mail_password::"
        },
        {
          "name": "ADMIN_EMAIL",
          "valueFrom": "arn:aws:secretsmanager:region:account:secret:email-management/app:admin_email::"
        }
      ],
      "logConfiguration": {
        "logDriver": "awslogs",
        "options": {
          "awslogs-group": "/ecs/email-management",
          "awslogs-region": "region",
          "awslogs-stream-prefix": "ecs"
        }
      },
      "healthCheck": {
        "command": [
          "CMD-SHELL",
          "curl -f http://localhost:8080/actuator/health || exit 1"
        ],
        "interval": 30,
        "timeout": 5,
        "retries": 3,
        "startPeriod": 60
      }
    }
  ]
}
```

#### Step 3: Push to ECR and Deploy

```bash
# Build and push Docker image
aws ecr get-login-password --region region | docker login --username AWS --password-stdin account.dkr.ecr.region.amazonaws.com
docker build -t email-management .
docker tag email-management:latest account.dkr.ecr.region.amazonaws.com/email-management:latest
docker push account.dkr.ecr.region.amazonaws.com/email-management:latest

# Register task definition
aws ecs register-task-definition --cli-input-json file://task-definition.json

# Update service
aws ecs update-service \
  --cluster email-management-cluster \
  --service email-management-service \
  --force-new-deployment
```

### Option 2: Docker Compose with Environment File

For simpler deployments (not recommended for production):

1. **Create production environment file**
   ```bash
   cp .env.example .env.prod
   # Update with production values
   ```

2. **Run with compose**
   ```bash
   docker-compose -f docker-compose.prod.yml up -d
   ```

### Option 3: Traditional VM/Server Deployment

1. **Install Java 17**
   ```bash
   sudo apt-get install openjdk-17-jre
   ```

2. **Download and run JAR**
   ```bash
   # Set environment variables
   export SPRING_PROFILES_ACTIVE=prod
   export DB_URL=jdbc:postgresql://db-host:5432/mails
   export DB_USERNAME=$(aws secretsmanager get-secret-value --secret-id email-management/db --query 'SecretString' --output text | jq -r '.username')
   # ... other environment variables
   
   # Run application
   java -XX:+UseG1GC -XX:MaxRAMPercentage=75.0 -jar EmailManagementNew-0.0.1-SNAPSHOT.jar
   ```

3. **Setup systemd service** (optional)
   ```bash
   sudo tee /etc/systemd/system/email-management.service > /dev/null <<EOF
   [Unit]
   Description=Email Management Service
   After=network.target
   
   [Service]
   Type=simple
   User=appuser
   EnvironmentFile=/opt/email-management/.env
   ExecStart=/usr/bin/java -XX:+UseG1GC -XX:MaxRAMPercentage=75.0 -jar /opt/email-management/app.jar
   Restart=always
   StandardOutput=journal
   StandardError=journal
   
   [Install]
   WantedBy=multi-user.target
   EOF
   
   sudo systemctl daemon-reload
   sudo systemctl enable email-management
   sudo systemctl start email-management
   ```

## Database Migrations

On first deployment, Flyway will automatically run migrations:

1. **Baseline existing database** (if migrating from old setup)
   ```sql
   -- Connect to your database and run:
   INSERT INTO flyway_schema_history (installed_rank, version, description, type, script, checksum, installed_by, installed_on, execution_time, success) 
   VALUES (1, 1, 'Initial Database Schema', 'BASELINE', '<baseline>', null, 'admin', now(), 0, true);
   ```

2. **Create new migration** (when schema changes)
   ```sql
   -- Create file: src/main/resources/db/migration/V2__Add_new_column.sql
   ALTER TABLE users ADD COLUMN new_column VARCHAR(255);
   ```

## Monitoring & Health Checks

### Health Endpoints

```bash
# Health check
curl http://localhost:8080/actuator/health

# Metrics
curl http://localhost:8080/actuator/metrics

# Specific metric
curl http://localhost:8080/actuator/metrics/jvm.memory.used
```

### Logs

```bash
# Development
tail -f logs/application.log

# Docker
docker logs -f email-management

# ECS
aws logs tail /ecs/email-management --follow
```

## Rollback Procedure

1. **Stop current deployment**
   ```bash
   docker stop email-management
   # or
   aws ecs update-service --cluster cluster-name --service service-name --desired-count 0
   ```

2. **Deploy previous version**
   ```bash
   docker run -e ... previous-image:tag
   # or
   aws ecs update-service --cluster cluster-name --service service-name --task-definition previous-definition
   ```

## Security Checklist

- [ ] Environment variables set for all secrets
- [ ] Database user has minimal required permissions
- [ ] HTTPS/TLS configured for frontend
- [ ] API behind load balancer with WAF
- [ ] Health checks configured
- [ ] Logging enabled and monitored
- [ ] Secrets Manager access restricted to service role
- [ ] Database backups configured
- [ ] Database connections encrypted
- [ ] Application logs don't contain sensitive data

## Troubleshooting

### Database Connection Issues
```bash
# Check connection string
echo $DB_URL

# Test PostgreSQL connection
psql -h $DB_HOSTNAME -U $DB_USERNAME -d mails -c "SELECT 1"
```

### Email Not Sending
```bash
# Check mail configuration
curl -X GET http://localhost:8080/actuator/metrics/mail.sent

# Verify Gmail app password is correct (not regular password)
```

### Health Check Failing
```bash
# Check application logs
docker logs email-management

# Verify port is open
curl -v http://localhost:8080/actuator/health
```

## Performance Optimization

### JVM Tuning
```bash
java -XX:+UseG1GC \
     -XX:MaxRAMPercentage=75.0 \
     -XX:InitiatingHeapOccupancyPercent=35 \
     -XX:+PrintGCDetails \
     -Xms1g -Xmx3g \
     -jar app.jar
```

### Database Connection Pool
Adjust in `application-prod.properties`:
```properties
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
```

## Support & Documentation

- Spring Boot: https://spring.boot.io
- AWS ECS: https://aws.amazon.com/ecs/
- Docker: https://docs.docker.com
- PostgreSQL: https://www.postgresql.org/docs/

