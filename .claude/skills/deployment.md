# 运维部署 Skill

## Purpose
Guide deployment and operational procedures for the EMS system — Docker Compose orchestration, database backup/restore, monitoring, and troubleshooting.

## When to Use
- Deploying the system to any environment
- User says "deploy", "部署", "运维", "production", "上线"
- Setting up CI/CD pipelines
- Troubleshooting production issues
- Database backup/restore

## Deployment Architecture

```
                    Internet
                       │
                       ▼
                ┌─────────────┐
                │   Nginx:80  │  Reverse Proxy
                └──────┬──────┘
                       │
          ┌────────────┼────────────┐
          ▼            ▼            ▼
    /api/* ->    /              Static Files
    Backend:8080 Frontend Dist
                       │
          ┌────────────┼────────────┐
          ▼            ▼            ▼
       MySQL:3306  MongoDB:27017  Redis:6379
```

## Docker Compose Quick Reference

### Start / Stop
```bash
# Start all services (detached)
docker-compose up -d

# Start specific services
docker-compose up -d mysql mongodb redis

# Stop all services
docker-compose down

# Stop and remove volumes (⚠️ DESTRUCTIVE)
docker-compose down -v

# Restart a single service
docker-compose restart backend

# Rebuild and restart
docker-compose up -d --build backend
```

### Logs
```bash
# All services
docker-compose logs -f

# Specific service with tail
docker-compose logs -f --tail=100 backend

# Last 30 minutes
docker-compose logs --since=30m backend
```

### Health Checks
```bash
# Check all service statuses
docker-compose ps

# Backend health
curl http://localhost:8080/actuator/health

# MySQL connectivity
docker exec ems-mysql mysqladmin ping -uems -pems123

# MongoDB connectivity
docker exec ems-mongodb mongosh --eval "db.runCommand({ping:1})" -u ems -p ems123

# Redis connectivity
docker exec ems-redis redis-cli ping
```

## Environment Configuration

### docker/.env (Production)
```bash
# MySQL
MYSQL_ROOT_PASSWORD=root123
MYSQL_DATABASE=ems
MYSQL_USER=ems
MYSQL_PASSWORD=ems123

# MongoDB
MONGO_INITDB_ROOT_USERNAME=admin
MONGO_INITDB_ROOT_PASSWORD=admin123
MONGO_INITDB_DATABASE=ems
MONGO_USER=ems
MONGO_PASSWORD=ems123

# Redis
REDIS_PASSWORD=redis123

# Backend
JAVA_OPTS=-Xms512m -Xmx1024m
SPRING_PROFILES_ACTIVE=prod

# Frontend
VITE_API_BASE_URL=/api
```

### application-prod.yml (Key Settings)
```yaml
spring:
  datasource:
    url: jdbc:mysql://mysql:3306/ems?useUnicode=true&characterEncoding=utf8mb4
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      idle-timeout: 300000
  data:
    mongodb:
      uri: mongodb://ems:ems123@mongodb:27017/ems
    redis:
      host: redis
      password: redis123
      timeout: 3000ms
      lettuce:
        pool:
          max-active: 16
          max-idle: 8
```

## Database Operations

### MySQL Backup
```bash
# Dump entire database
docker exec ems-mysql mysqldump -uems -pems123 ems > backup_$(date +%Y%m%d).sql

# Dump specific tables
docker exec ems-mysql mysqldump -uems -pems123 ems employee department > backup_employees.sql
```

### MySQL Restore
```bash
# Restore from dump
docker exec -i ems-mysql mysql -uems -pems123 ems < backup_20240604.sql
```

### MongoDB Backup
```bash
# Dump entire database
docker exec ems-mongodb mongodump -u ems -p ems123 --authenticationDatabase ems --db ems --out /tmp/backup
docker cp ems-mongodb:/tmp/backup ./mongo_backup_$(date +%Y%m%d)
```

### MongoDB Restore
```bash
docker cp ./mongo_backup ems-mongodb:/tmp/backup
docker exec ems-mongodb mongorestore -u ems -p ems123 --authenticationDatabase ems --db ems /tmp/backup/ems
```

## Monitoring

### Key Metrics to Watch
| Metric | Source | Alert Threshold |
|--------|--------|-----------------|
| API response time | Nginx access log | >2s p95 |
| MySQL connections | SHOW PROCESSLIST | >80% pool |
| MongoDB connections | serverStatus | >80% pool |
| JVM heap usage | /actuator/metrics | >85% |
| Redis memory | INFO memory | >80% maxmemory |
| Disk space | df -h | >85% |

### Health Check Endpoints
```bash
# Spring Boot Actuator
curl http://localhost:8080/actuator/health
curl http://localhost:8080/actuator/metrics
curl http://localhost:8080/actuator/info

# Custom health check (includes MySQL + MongoDB + Redis)
curl http://localhost:8080/api/health
```

## Rollback Procedure
```bash
# 1. Stop current deployment
docker-compose down

# 2. Switch to previous version tag
git checkout v1.2.3

# 3. Rebuild and start
docker-compose up -d --build

# 4. Verify health
curl http://localhost:8080/actuator/health

# 5. Restore DB if needed
docker exec -i ems-mysql mysql -uems -pems123 ems < rollback_backup.sql
```

## Troubleshooting Common Issues

### Issue: Backend can't connect to MySQL
```bash
# Check network
docker network inspect docker_ems-network
# Check MySQL is ready
docker logs ems-mysql | grep "ready for connections"
# Restart backend after MySQL
docker-compose restart backend
```

### Issue: Frontend 502 Bad Gateway
```bash
# Check if backend is running
docker-compose ps backend
# Check Nginx error log
docker logs ems-nginx | tail -20
# Verify Nginx config mounted correctly
docker exec ems-nginx nginx -t
```

### Issue: Slow dashboard queries
```bash
# Check Redis cache hit rate
docker exec ems-redis redis-cli -a redis123 INFO stats | grep keyspace
# Clear and rebuild cache
curl -X DELETE http://localhost:8080/api/dashboard/cache
# Check MongoDB indexes
docker exec ems-mongodb mongosh -u ems -p ems123 ems --eval "db.performance_review.getIndexes()"
```

## SSL Configuration (Nginx)
```nginx
server {
    listen 443 ssl http2;
    server_name your-domain.com;

    ssl_certificate     /etc/nginx/certs/fullchain.pem;
    ssl_certificate_key /etc/nginx/certs/privkey.pem;
    ssl_protocols       TLSv1.2 TLSv1.3;
    ssl_ciphers         HIGH:!aNULL:!MD5;

    # ... rest of config
}

server {
    listen 80;
    server_name your-domain.com;
    return 301 https://$host$request_uri;
}
```

## Performance Tuning

### JVM Options
```
JAVA_OPTS=-Xms512m -Xmx2048m -XX:+UseG1GC -XX:MaxGCPauseMillis=200
```

### MySQL Configuration
```ini
[mysqld]
innodb_buffer_pool_size = 512M
innodb_log_file_size = 256M
max_connections = 200
character-set-server = utf8mb4
collation-server = utf8mb4_unicode_ci
```

### Nginx Caching
```nginx
location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2)$ {
    expires 30d;
    add_header Cache-Control "public, immutable";
}
```
