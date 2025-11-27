# Docker Deployment Guide

This guide explains how to run the Payment Gateway application using Docker and Docker Compose.

## Prerequisites

- Docker 20.10+
- Docker Compose 2.0+

## Quick Start

### 1. Create Environment File

Create a `.env` file in the project root:

```bash
cp .env.example .env
```

Edit `.env` with your actual credentials:

```env
# Database Configuration
DB_NAME=payment_gateway
DB_USERNAME=postgres
DB_PASSWORD=your_secure_password

# API Security
API_KEY=your_secure_api_key

# Stripe Configuration
STRIPE_SECRET_KEY=sk_test_your_stripe_secret_key
STRIPE_WEBHOOK_SECRET=whsec_your_webhook_secret

# Paymob Configuration
PAYMOB_API_KEY=your_paymob_api_key
PAYMOB_CARD_INTEGRATION_ID=your_integration_id
PAYMOB_IFRAME_ID=your_iframe_id
PAYMOB_HMAC_SECRET=your_hmac_secret
```

### 2. Start Services

```bash
docker-compose up -d
```

This will:
- Start PostgreSQL database
- Build the Spring Boot application
- Run database migrations
- Start the application on port 8080

### 3. Verify Services

**Check if services are running:**
```bash
docker-compose ps
```

**Check application health:**
```bash
curl http://localhost:8080/actuator/health
```

**View logs:**
```bash
# All services
docker-compose logs -f

# Application only
docker-compose logs -f payment-gateway

# Database only
docker-compose logs -f postgres
```

### 4. Access the Application

- **API Base URL**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/api-docs
- **Health Check**: http://localhost:8080/actuator/health

### 5. Test Payment Flow

```bash
curl -X POST http://localhost:8080/api/payments/initiate \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "productId": 1,
    "countryId": 1
  }'
```

## Docker Commands

### Start Services

```bash
# Start in background
docker-compose up -d

# Start with logs
docker-compose up

# Rebuild and start
docker-compose up --build
```

### Stop Services

```bash
# Stop services
docker-compose stop

# Stop and remove containers
docker-compose down

# Stop and remove containers + volumes (WARNING: deletes database)
docker-compose down -v
```

### View Logs

```bash
# All services with tail
docker-compose logs -f --tail=100

# Application only
docker-compose logs -f payment-gateway

# Last 50 lines
docker-compose logs --tail=50 payment-gateway
```

### Execute Commands in Container

```bash
# Access application container shell
docker-compose exec payment-gateway sh

# Access database container
docker-compose exec postgres psql -U postgres -d payment_gateway

# Check database tables
docker-compose exec postgres psql -U postgres -d payment_gateway -c "\dt"
```

### Restart Services

```bash
# Restart all services
docker-compose restart

# Restart only application
docker-compose restart payment-gateway
```

### Scale Services (if needed)

```bash
# Run multiple instances of the application
docker-compose up --scale payment-gateway=3
```

## Development Mode

For development with hot reload and debugging:

```bash
docker-compose -f docker-compose.yml -f docker-compose.dev.yml up
```

Features:
- Source code mounted as volume
- Hot reload enabled
- Debug port exposed on 5005
- Detailed logging

**Connect debugger:**
- Host: localhost
- Port: 5005

## Production Deployment

### 1. Production Docker Compose

Create `docker-compose.prod.yml`:

```yaml
version: '3.8'

services:
  postgres:
    environment:
      POSTGRES_PASSWORD: ${DB_PASSWORD}  # Use strong password
    volumes:
      - postgres_data:/var/lib/postgresql/data
    restart: always
    
  payment-gateway:
    environment:
      SPRING_PROFILES_ACTIVE: prod
      JAVA_OPTS: "-Xms512m -Xmx1024m -XX:+UseG1GC"
    restart: always
    deploy:
      resources:
        limits:
          cpus: '2'
          memory: 2G
        reservations:
          cpus: '1'
          memory: 1G

volumes:
  postgres_data:
    driver: local
```

### 2. Run in Production

```bash
docker-compose -f docker-compose.yml -f docker-compose.prod.yml up -d
```

### 3. Production Checklist

- ✅ Use strong passwords
- ✅ Set `SPRING_PROFILES_ACTIVE=prod`
- ✅ Configure proper JVM heap sizes
- ✅ Set up SSL/TLS (reverse proxy)
- ✅ Configure log rotation
- ✅ Set up monitoring (Prometheus, Grafana)
- ✅ Configure backup for PostgreSQL
- ✅ Use Docker secrets for sensitive data
- ✅ Implement rate limiting
- ✅ Set up firewall rules

## Dockerfile Breakdown

### Multi-Stage Build

The Dockerfile uses multi-stage build for optimization:

**Stage 1: Build**
- Uses Maven image
- Downloads dependencies
- Compiles application
- Creates JAR file

**Stage 2: Runtime**
- Uses lightweight JRE image
- Copies only JAR file
- Runs as non-root user
- Includes health check

### Benefits

- **Smaller image size**: ~200MB vs ~600MB
- **Faster deployments**: Only runtime dependencies
- **More secure**: No build tools in production image
- **Better caching**: Dependencies cached separately

## Docker Compose Architecture

```
┌─────────────────────────────────────┐
│         Docker Network              │
│      (payment-network)              │
│                                     │
│  ┌──────────────┐  ┌─────────────┐ │
│  │  PostgreSQL  │  │   Payment   │ │
│  │   Database   │◄─┤   Gateway   │ │
│  │    (5432)    │  │    (8080)   │ │
│  └──────────────┘  └─────────────┘ │
│         │                  │        │
│    [Volume]           [Published]   │
│  postgres_data         Port 8080    │
└─────────────────────────────────────┘
```

## Environment Variables

### Required Variables

| Variable | Description | Example |
|----------|-------------|---------|
| DB_PASSWORD | Database password | `secure_password` |
| STRIPE_SECRET_KEY | Stripe API key | `sk_test_...` |
| PAYMOB_API_KEY | Paymob API key | `ZXlKMG...` |
| PAYMOB_CARD_INTEGRATION_ID | Paymob integration ID | `12345` |
| PAYMOB_IFRAME_ID | Paymob iframe ID | `67890` |

### Optional Variables

| Variable | Default | Description |
|----------|---------|-------------|
| DB_NAME | payment_gateway | Database name |
| DB_USERNAME | postgres | Database user |
| DB_PORT | 5432 | Database port |
| API_KEY | default-api-key | API authentication key |
| SPRING_PROFILES_ACTIVE | default | Spring profile |

## Volume Management

### Backup Database

```bash
# Create backup
docker-compose exec -T postgres pg_dump -U postgres payment_gateway > backup.sql

# With timestamp
docker-compose exec -T postgres pg_dump -U postgres payment_gateway > backup_$(date +%Y%m%d_%H%M%S).sql
```

### Restore Database

```bash
# Stop application
docker-compose stop payment-gateway

# Restore backup
docker-compose exec -T postgres psql -U postgres payment_gateway < backup.sql

# Start application
docker-compose start payment-gateway
```

### Remove Volumes

```bash
# WARNING: This deletes all database data
docker-compose down -v
```

## Troubleshooting

### Issue: Application won't start

**Check logs:**
```bash
docker-compose logs payment-gateway
```

**Common causes:**
- Database not ready (wait for health check)
- Missing environment variables
- Invalid API keys

### Issue: Database connection refused

**Solution:**
```bash
# Check if database is healthy
docker-compose ps

# Check database logs
docker-compose logs postgres

# Verify network connectivity
docker-compose exec payment-gateway ping postgres
```

### Issue: Port already in use

**Solution:**
```bash
# Change port in docker-compose.yml
services:
  payment-gateway:
    ports:
      - "8081:8080"  # Use different host port
```

### Issue: Out of memory

**Solution:**
```bash
# Increase memory limit in docker-compose.yml
services:
  payment-gateway:
    deploy:
      resources:
        limits:
          memory: 2G
```

### Issue: Slow build

**Solution:**
```bash
# Use build cache
docker-compose build --no-cache

# Or pull base images first
docker pull maven:3.9.5-eclipse-temurin-17-alpine
docker pull eclipse-temurin:17-jre-alpine
```

## Performance Optimization

### 1. Resource Limits

Set appropriate CPU and memory limits:

```yaml
services:
  payment-gateway:
    deploy:
      resources:
        limits:
          cpus: '2'
          memory: 2G
        reservations:
          cpus: '1'
          memory: 1G
```

### 2. JVM Tuning

Add JVM parameters for better performance:

```yaml
environment:
  JAVA_OPTS: >-
    -Xms512m 
    -Xmx1024m 
    -XX:+UseG1GC 
    -XX:MaxGCPauseMillis=200
    -XX:+UseStringDeduplication
```

### 3. PostgreSQL Tuning

```yaml
services:
  postgres:
    command: >
      postgres
      -c shared_buffers=256MB
      -c effective_cache_size=1GB
      -c maintenance_work_mem=64MB
      -c checkpoint_completion_target=0.9
```

## Monitoring

### Health Checks

Both services have health checks configured:

**Application:**
```bash
curl http://localhost:8080/actuator/health
```

**Database:**
```bash
docker-compose exec postgres pg_isready -U postgres
```

### Metrics

Access application metrics:
```bash
curl http://localhost:8080/actuator/metrics
```

### Container Stats

```bash
# Real-time stats
docker stats

# Specific container
docker stats payment-gateway-app
```

## CI/CD Integration

### GitHub Actions Example

```yaml
name: Build and Push Docker Image

on:
  push:
    branches: [main]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      
      - name: Build Docker image
        run: docker build -t payment-gateway:latest .
      
      - name: Run tests
        run: docker-compose run payment-gateway mvn test
      
      - name: Push to registry
        run: |
          echo ${{ secrets.DOCKER_PASSWORD }} | docker login -u ${{ secrets.DOCKER_USERNAME }} --password-stdin
          docker tag payment-gateway:latest username/payment-gateway:latest
          docker push username/payment-gateway:latest
```

## Security Best Practices

1. **Use Docker secrets** for sensitive data in production
2. **Run as non-root user** (already configured)
3. **Keep base images updated**
4. **Scan images for vulnerabilities**: `docker scan payment-gateway:latest`
5. **Use .dockerignore** to exclude sensitive files
6. **Enable Docker Content Trust**
7. **Limit container capabilities**
8. **Use read-only file systems where possible**

## Additional Resources

- [Docker Documentation](https://docs.docker.com/)
- [Docker Compose Documentation](https://docs.docker.com/compose/)
- [Spring Boot with Docker](https://spring.io/guides/gs/spring-boot-docker/)
- [PostgreSQL Docker Hub](https://hub.docker.com/_/postgres)

## Summary

You now have a fully containerized payment gateway application with:

✅ Multi-stage optimized Docker build  
✅ PostgreSQL database with persistence  
✅ Health checks for all services  
✅ Development and production configurations  
✅ Environment-based configuration  
✅ Volume management for data persistence  
✅ Network isolation  
✅ Automatic database migrations  

**Start with**: `docker-compose up -d`  
**Check health**: `curl http://localhost:8080/actuator/health`  
**View logs**: `docker-compose logs -f`  
**Stop**: `docker-compose down`


