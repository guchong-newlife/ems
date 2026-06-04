# 数据库设计文档 - 企业员工管理系统

## 概述
系统采用 MySQL + MongoDB 混合存储架构：
- **MySQL**: 存储部门树、员工基本信息、操作日志（关系型、事务性数据）
- **MongoDB**: 存储员工详细信息、绩效考核记录、薪资记录（半结构化、时序性数据）

## MySQL 表设计

### employee（员工基本信息表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 自增主键 |
| employee_no | VARCHAR(20) UNIQUE | 工号（如 EMP20240001） |
| name | VARCHAR(50) | 姓名 |
| phone | VARCHAR(20) | 手机号（已索引） |
| email | VARCHAR(100) | 邮箱 |
| job_level | VARCHAR(10) | 职级 P3-P12（已索引） |
| department_id | BIGINT FK | 部门ID（已索引） |
| city | VARCHAR(50) | 入职城市（已索引） |
| status | TINYINT | 1=在职 2=离职 3=停职 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

### department（部门表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 自增主键 |
| name | VARCHAR(50) | 部门名称 |
| code | VARCHAR(20) UNIQUE | 部门编码 |
| parent_id | BIGINT FK | 上级部门ID（树形结构） |
| level | TINYINT | 1=一级 2=二级 3=三级 |
| sort_order | INT | 排序序号 |

### operation_log（操作日志表）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 自增主键 |
| operation_type | VARCHAR(20) | CREATE/UPDATE/DELETE |
| target_type | VARCHAR(50) | EMPLOYEE/DEPARTMENT |
| target_id | BIGINT | 目标ID |
| target_name | VARCHAR(100) | 目标名称 |
| description | VARCHAR(500) | 操作描述 |
| old_data | TEXT | 变更前JSON快照 |
| new_data | TEXT | 变更后JSON快照 |
| create_time | DATETIME | 操作时间 |

## MongoDB 集合设计

### employee_detail（员工详细信息）
```json
{
  "employee_id": 1001,
  "age": 28,
  "gender": "男",
  "marital_status": "已婚",
  "education": "本科",
  "school": "清华大学",
  "major": "计算机科学与技术",
  "graduation_date": "2019-06-30",
  "home_address": "北京市海淀区...",
  "emergency_contact": {
    "name": "张三丰",
    "relation": "父子",
    "phone": "138xxxx1234"
  },
  "city": "北京",
  "entry_date": "2019-07-01",
  "job_level_history": [
    { "level": "P3", "effective_date": "2019-07-01", "reason": "入职定级" }
  ],
  "salary": 18000
}
```

### performance_review（绩效考核记录）
```json
{
  "employee_id": 1001,
  "employee_name": "张三",
  "department_id": 201,
  "department_name": "技术研发中心-后端开发组",
  "period": "2024Q1",
  "type": "QUARTERLY",
  "score": 92.5,
  "grade": "A",
  "comment": "本季度表现优异",
  "reviewer": "王经理",
  "review_date": "2024-04-01"
}
```

### salary_record（薪资记录）
```json
{
  "employee_id": 1001,
  "base_salary": 18000,
  "bonus": 5000,
  "allowance": 2000,
  "deduction": 1500,
  "total_salary": 23500,
  "effective_date": "2024-06-01",
  "change_type": "年度调整",
  "change_reason": "年度薪资调整"
}
```

## 索引策略
- MySQL: 主键索引 + 外键索引 + 查询字段索引（name, phone, city, job_level, status）
- MongoDB: employee_id唯一索引 + 复合索引（employee_id + period/date）+ 查询字段索引

## 读写策略
- 写入顺序: MySQL → MongoDB (异步)
- 读取顺序: MySQL查询存在性 → MongoDB获取详细信息
- 一致性: 最终一致性（MongoDB写入失败不影响MySQL事务提交）
