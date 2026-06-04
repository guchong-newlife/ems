# 企业员工管理系统 (Enterprise Employee Management System)

企业级员工管理系统，支持3000+员工数据管理，包含数据看板、员工CRUD、操作审计等核心功能。

## 技术栈

- **前端**: Vue 3 + TypeScript + Vite + Element Plus + ECharts
- **后端**: Spring Boot 3 + MyBatis-Plus + Spring Data MongoDB + Redis
- **数据库**: MySQL 8.0 + MongoDB 6.0
- **部署**: Docker + Docker Compose + Nginx

## 快速开始

### 环境要求
- Docker Desktop 4.x+
- Node.js 18+
- Java 17+
- Maven 3.9+
- Python 3.10+ (种子数据生成)

### 一键启动

```bash
# 1. 生成种子数据
cd scripts
python generate_data.py

# 2. 启动所有服务
cd ../docker
docker-compose up -d

# 3. 访问系统
# 前端: http://localhost
# API文档: http://localhost:8080/doc.html
# Swagger: http://localhost:8080/swagger-ui.html
```

### 本地开发

```bash
# 启动基础设施
cd docker && docker-compose up -d mysql mongodb redis

# 启动后端 (端口 8080)
cd backend && mvn spring-boot:run -Dspring-boot.run.profiles=dev

# 启动前端 (端口 5173)
cd frontend && npm install && npm run dev
```

## 功能模块

### 数据看板
- 部门人数分布折线图
- 年龄段饼图
- 城市分布饼图
- 绩效等级饼图
- 薪资范围饼图
- 绩效考核趋势柱状图

### 员工管理
- 员工信息分页查询（按姓名/部门/城市/职级筛选）
- 新增员工（基本信息 + 详细信息）
- 编辑员工（自动记录变更日志）
- 删除员工（软删除）
- 员工详情查看（含职级晋升时间线、绩效记录、薪资记录）

### 操作历史
- 所有增删改操作自动记录
- 按操作类型/日期范围筛选
- 变更前后数据对比

## 项目结构

```
├── frontend/          # Vue 3 前端
├── backend/           # Spring Boot 后端
├── docker/            # Docker 部署配置
├── scripts/           # 工具脚本
├── docs/              # 项目文档
└── .claude/skills/    # AI 辅助开发技能
```

## 数据库设计

- **MySQL**: `department`(部门树), `employee`(基本信息), `operation_log`(操作日志)
- **MongoDB**: `employee_detail`(详细信息), `performance_review`(绩效考核), `salary_record`(薪资记录)

## API文档

启动后端后访问: http://localhost:8080/doc.html
