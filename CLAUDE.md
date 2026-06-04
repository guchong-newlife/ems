# CLAUDE.md - 企业员工管理系统 (EMS)

## Project Overview
Enterprise Employee Management System (企业员工管理系统) — a full-stack application for managing 3000+ employees across 88 departments.

## Tech Stack

| Layer | Technology | Version |
|-------|-----------|---------|
| Frontend | Vue 3 + TypeScript + Vite | Latest |
| UI Library | Element Plus | ^2.x |
| Charts | ECharts | ^5.x |
| State | Pinia | ^2.x |
| HTTP | Axios | ^1.x |
| Backend | Spring Boot | 3.x |
| Build | Maven | 3.9+ |
| ORM (MySQL) | MyBatis-Plus | 3.5+ |
| ODM (MongoDB) | Spring Data MongoDB | 4.x |
| Cache | Redis | 7.x |
| API Docs | SpringDoc OpenAPI + Knife4j | Latest |
| Container | Docker + Docker Compose | Latest |
| DB Migration | Flyway | 9.x |

## Project Structure

```
e:\code\doc\
├── frontend/          # Vue 3 SPA
├── backend/           # Spring Boot REST API
├── docker/            # Docker Compose + configs
├── scripts/           # Seed data generation
├── docs/              # Project documentation
└── .claude/skills/    # AI-assisted development skills
```

## Commands

### Development
```bash
# Frontend dev server (port 5173)
cd frontend && npm run dev

# Backend dev server (port 8080)
cd backend && mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Start infrastructure only (MySQL, MongoDB, Redis)
cd docker && docker-compose up -d mysql mongodb redis
```

### Docker (Full Stack)
```bash
cd docker
docker-compose up -d                    # Start all services
docker-compose down                     # Stop all services
docker-compose logs -f backend          # Backend logs
docker-compose logs -f frontend         # Frontend logs
```

### Database
```bash
# MySQL CLI
docker exec -it ems-mysql mysql -uems -pems123 ems

# MongoDB CLI
docker exec -it ems-mongodb mongosh -u ems -p ems123 ems

# Generate seed data
cd scripts && python generate_data.py
```

### Testing
```bash
# Backend tests
cd backend && mvn test

# Frontend tests
cd frontend && npm run test
```

## Architecture Notes

### Dual-Database Pattern
- **MySQL**: Employee basic info (identity, department, status), Department tree, Operation logs
- **MongoDB**: Employee detail (age, education, contacts), Performance reviews, Salary records
- Write order: MySQL first (transactional) → MongoDB second (async with retry)
- Read order: Check MySQL existence → fetch MongoDB detail

### API Conventions
- All responses use unified `Result<T>` format: `{code, message, data, timestamp}`
- Pagination: `{records, total, page, size, pages}`
- Soft delete for employees (status=2 instead of row deletion)
- AOP-based automatic operation logging via `@OperationLog` annotation

### Frontend Conventions
- Vue 3 Composition API with `<script setup lang="ts">`
- Element Plus components with Chinese locale
- ECharts via `useChart` composable (auto init/resize/cleanup)
- API calls via Axios instance in `src/api/request.ts`

### Caching Strategy
- Dashboard data cached in Redis with 1-hour TTL
- Cache keys: `dashboard:summary`, `dashboard:age-dist`, etc.
- Manual eviction via `DELETE /api/dashboard/cache`

## Key Design Decisions
1. MyBatis-Plus over JPA — better SQL control for Chinese enterprise patterns
2. MySQL + MongoDB hybrid — relational for identity, document for semi-structured detail
3. DTO/VO separation — prevents over-posting, allows API contract evolution
4. AOP logging — decouples audit concerns from business logic
5. Multi-stage Docker builds — smaller production images
6. Flyway migrations — version-controlled, reproducible schema

## Domain Model

### Job Levels: P3 → P4 → ... → P12 (ascending seniority)
- P3-P6: Junior/Intermediate (pyramid base, ~70% of workforce)
- P7-P9: Senior/Lead (~25%)
- P10-P12: Principal/Architect/Director (~5%)

### Performance Grades: S (95+), A (85+), B (75+), C (60+), D (<60)

### Cities: 北京, 上海, 深圳, 杭州, 成都

### Departments: 8 first-level → 30 second-level → 50 third-level (88 total)
