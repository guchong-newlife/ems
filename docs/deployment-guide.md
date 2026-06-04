# 部署指南 - 企业员工管理系统

## 环境要求

| 组件 | 最低版本 |
|------|---------|
| Docker | 20.10+ |
| Docker Compose | 2.x+ |
| 内存 | 8GB+ (Docker) |
| 磁盘 | 20GB+ (含种子数据) |

## 一键部署

### 1. 克隆项目
```bash
cd e:\code\doc
```

### 2. 生成种子数据（可选）
```bash
cd scripts
python generate_data.py
```
将生成的 `departments.sql` 和 `employees.sql` 复制到 `docker/mysql/init/`，
将 `mongodb_seed.js` 复制到 `docker/mongodb/init/`。

### 3. 启动所有服务
```bash
cd docker
docker-compose up -d
```

首次启动会自动：
- 创建 MySQL 数据库和表结构（通过 init SQL）
- 初始化 MongoDB 集合和索引（通过 init JS）
- 导入种子数据（如已放置）

### 4. 验证部署

```bash
# 检查服务状态
docker-compose ps

# 访问前端
open http://localhost

# 访问API文档
open http://localhost:8080/doc.html

# 检查后端健康
curl http://localhost:8080/actuator/health
```

## 服务端口

| 服务 | 端口 |
|------|------|
| Nginx (前端) | 80 |
| Spring Boot (后端) | 8080 (内部) |
| MySQL | 3306 |
| MongoDB | 27017 |
| Redis | 6379 |

## 常用运维命令

```bash
# 查看日志
docker-compose logs -f backend
docker-compose logs -f --tail=100 mysql

# 重启服务
docker-compose restart backend

# 停止所有服务
docker-compose down

# 停止并删除数据卷（⚠️ 会丢失全部数据）
docker-compose down -v
```

## 数据库备份

```bash
# MySQL备份
docker exec ems-mysql mysqldump -uems -pems123 ems > backup_$(date +%Y%m%d).sql

# MongoDB备份
docker exec ems-mongodb mongodump -u ems -p ems123 --authenticationDatabase ems --db ems --out /tmp/backup
docker cp ems-mongodb:/tmp/backup ./mongo_backup
```

## 环境变量
所有配置通过 `docker/.env` 文件管理。主要变量：

| 变量 | 默认值 | 说明 |
|------|--------|------|
| MYSQL_PASSWORD | ems123 | MySQL密码 |
| MONGO_PASSWORD | ems123 | MongoDB密码 |
| REDIS_PASSWORD | redis123 | Redis密码 |
| SPRING_PROFILES_ACTIVE | prod | Spring环境 |
| JAVA_OPTS | -Xms512m -Xmx1024m | JVM参数 |
