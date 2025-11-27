# Docker Quick Reference

## 🚀 Quick Start

### Method 1: Using Start Scripts (Easiest)

**Windows:**
```cmd
start.bat
```

**Linux/Mac:**
```bash
./start.sh
```

Interactive menu will guide you through:
- Starting services
- Stopping services
- Viewing logs
- Rebuilding
- Checking status

---

### Method 2: Docker Compose Commands

```bash
# Start everything
docker-compose up -d

# Stop everything
docker-compose down

# View logs
docker-compose logs -f

# Rebuild and start
docker-compose up --build -d
```

---

## 📋 Essential Commands

### Service Management

```bash
# Start services in background
docker-compose up -d

# Start with logs visible
docker-compose up

# Stop services (keep volumes)
docker-compose down

# Stop and remove volumes (⚠️ deletes database)
docker-compose down -v

# Restart services
docker-compose restart

# Restart only application
docker-compose restart payment-gateway
```

### Viewing Logs

```bash
# Follow all logs
docker-compose logs -f

# Follow application logs only
docker-compose logs -f payment-gateway

# Last 100 lines
docker-compose logs --tail=100 payment-gateway

# Search logs for errors
docker-compose logs payment-gateway | grep ERROR
```

### Service Status

```bash
# Check running services
docker-compose ps

# Check health status
curl http://localhost:8080/actuator/health

# Container stats
docker stats payment-gateway-app
```

### Database Operations

```bash
# Access PostgreSQL CLI
docker-compose exec postgres psql -U postgres -d payment_gateway

# List all tables
docker-compose exec postgres psql -U postgres -d payment_gateway -c "\dt"

# Query data
docker-compose exec postgres psql -U postgres -d payment_gateway -c "SELECT * FROM country;"

# Backup database
docker-compose exec -T postgres pg_dump -U postgres payment_gateway > backup_$(date +%Y%m%d).sql

# Restore database
docker-compose exec -T postgres psql -U postgres payment_gateway < backup.sql
```

### Container Shell Access

```bash
# Access application container
docker-compose exec payment-gateway sh

# Access database container
docker-compose exec postgres sh
```

---

## 🔧 Development Mode

### Start with Hot Reload & Debugging

```bash
docker-compose -f docker-compose.yml -f docker-compose.dev.yml up
```

**Features:**
- Source code hot reload
- Debug port: `localhost:5005`
- Verbose logging
- Dev database

**Connect Debugger:**
- Host: `localhost`
- Port: `5005`
- Type: Remote JVM Debug

---

## 🏥 Health Checks

### Application Health

```bash
# Via curl
curl http://localhost:8080/actuator/health

# Via browser
http://localhost:8080/actuator/health
```

**Expected Response:**
```json
{
  "status": "UP"
}
```

### Database Health

```bash
docker-compose exec postgres pg_isready -U postgres
```

### All Services

```bash
docker-compose ps
```

---

## 🐛 Troubleshooting

### Application Won't Start

```bash
# Check logs
docker-compose logs payment-gateway

# Check if database is ready
docker-compose ps

# Restart services
docker-compose restart
```

### Port Already in Use

**Solution 1: Stop other services using port 8080**

**Solution 2: Change port in docker-compose.yml**
```yaml
services:
  payment-gateway:
    ports:
      - "8081:8080"  # Use port 8081 instead
```

### Database Connection Failed

```bash
# Check if postgres is healthy
docker-compose ps

# Check postgres logs
docker-compose logs postgres

# Test connectivity
docker-compose exec payment-gateway ping postgres
```

### Out of Memory

```bash
# Check memory usage
docker stats

# Increase memory in docker-compose.yml
services:
  payment-gateway:
    deploy:
      resources:
        limits:
          memory: 2G
```

### Clean Up

```bash
# Remove unused images
docker image prune -a

# Remove unused volumes
docker volume prune

# Remove everything (⚠️ WARNING)
docker system prune -a --volumes
```

---

## 📊 Monitoring

### Real-time Metrics

```bash
# Container stats
docker stats

# Specific container
docker stats payment-gateway-app

# Application metrics
curl http://localhost:8080/actuator/metrics
```

### Logs

```bash
# Live logs (all services)
docker-compose logs -f

# Live logs (application only)
docker-compose logs -f payment-gateway

# Export logs to file
docker-compose logs payment-gateway > app.log
```

---

## 💾 Data Management

### Backup

```bash
# Backup database
docker-compose exec -T postgres pg_dump -U postgres payment_gateway > backup.sql

# With timestamp
docker-compose exec -T postgres pg_dump -U postgres payment_gateway > backup_$(date +%Y%m%d_%H%M%S).sql
```

### Restore

```bash
# Stop application first
docker-compose stop payment-gateway

# Restore
docker-compose exec -T postgres psql -U postgres payment_gateway < backup.sql

# Start application
docker-compose start payment-gateway
```

### Clear Database

```bash
# ⚠️ WARNING: This deletes all data
docker-compose down -v
docker-compose up -d
```

---

## 🔄 Updates & Rebuilds

### After Code Changes

```bash
# Rebuild and restart
docker-compose up --build -d

# Or
docker-compose build
docker-compose up -d
```

### Pull Latest Base Images

```bash
docker-compose pull
docker-compose up -d
```

### Force Clean Rebuild

```bash
docker-compose down
docker-compose build --no-cache
docker-compose up -d
```

---

## 🌐 Access Points

Once services are running:

| Service | URL | Description |
|---------|-----|-------------|
| **API Base** | http://localhost:8080 | Main API endpoint |
| **Swagger UI** | http://localhost:8080/swagger-ui.html | Interactive API docs |
| **API Docs** | http://localhost:8080/api-docs | OpenAPI JSON spec |
| **Health Check** | http://localhost:8080/actuator/health | Health status |
| **Metrics** | http://localhost:8080/actuator/metrics | Application metrics |
| **Database** | localhost:5432 | PostgreSQL (from host) |

---

## 🧪 Testing

### Test Payment Initiation

```bash
# US User (Stripe)
curl -X POST http://localhost:8080/api/payments/initiate \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "productId": 1, "countryId": 1}'

# Egypt User (Paymob)
curl -X POST http://localhost:8080/api/payments/initiate \
  -H "Content-Type: application/json" \
  -d '{"userId": 3, "productId": 1, "countryId": 4}'
```

### Check Transaction

```bash
curl http://localhost:8080/api/payments/transaction/1
```

---

## 📁 Configuration Files

| File | Purpose |
|------|---------|
| `Dockerfile` | Multi-stage build definition |
| `docker-compose.yml` | Production orchestration |
| `docker-compose.dev.yml` | Development overrides |
| `.dockerignore` | Build context exclusions |
| `.env` | Environment variables (create from .env.example) |

---

## 🎯 Common Workflows

### First Time Setup

```bash
1. cp .env.example .env
2. # Edit .env with your credentials
3. docker-compose up -d
4. curl http://localhost:8080/actuator/health
```

### Daily Development

```bash
# Start
docker-compose up -d

# Work on code...

# View logs if needed
docker-compose logs -f payment-gateway

# Stop when done
docker-compose down
```

### After Code Changes

```bash
docker-compose up --build -d
```

### Database Reset

```bash
docker-compose down -v
docker-compose up -d
# Database will be recreated with sample data
```

---

## 📚 More Information

- **Full Docker Guide**: [DOCKER.md](DOCKER.md)
- **Implementation Details**: [DOCKER_IMPLEMENTATION_SUMMARY.md](DOCKER_IMPLEMENTATION_SUMMARY.md)
- **Quick Start**: [QUICK_START.md](QUICK_START.md)
- **API Testing**: [API_TEST_EXAMPLES.md](API_TEST_EXAMPLES.md)
- **Full README**: [README.md](README.md)

---

## 💡 Tips

1. **Always check logs first** when troubleshooting: `docker-compose logs -f`
2. **Use health checks** to verify services: `docker-compose ps`
3. **Backup regularly** if working with important data
4. **Use dev mode** for development with hot reload
5. **Check .env file** if gateway APIs fail
6. **Monitor resources** with `docker stats` if performance issues

---

## ⚡ One-Liners

```bash
# Fresh start (delete everything and start clean)
docker-compose down -v && docker-compose up --build -d

# View all logs since start
docker-compose logs

# Follow only error logs
docker-compose logs -f | grep ERROR

# Check if app is responding
curl -f http://localhost:8080/actuator/health && echo "✓ Healthy" || echo "✗ Unhealthy"

# Quick database query
docker-compose exec postgres psql -U postgres -d payment_gateway -c "SELECT COUNT(*) FROM transactions;"

# Export all environment variables
docker-compose config
```

---

**Need Help?** Check [DOCKER.md](DOCKER.md) for comprehensive documentation!



