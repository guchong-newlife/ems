# API接口文档 - 企业员工管理系统

## 基础信息
- Base URL: `http://localhost:8080/api`
- 响应格式: 统一 `Result<T>` 格式
- 文档地址: `http://localhost:8080/doc.html` (Knife4j)

## 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {},
  "timestamp": 1717488000000
}
```

## 通用分页格式

```json
{
  "records": [],
  "total": 3000,
  "page": 1,
  "size": 20,
  "pages": 150
}
```

## 错误码

| 错误码 | 说明 |
|--------|------|
| 400 | 请求参数校验失败 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |
| 40001 | 员工不存在 |
| 40002 | 手机号已存在 |
| 40003 | 邮箱已存在 |
| 40004 | 部门不存在 |
| 40005 | 部门下有员工/子部门，无法删除 |
| 40006 | 无效的职级 |
| 40007 | 员工编号已存在 |

## API Endpoints

### 部门管理

#### GET /api/departments - 获取部门树
返回所有启用部门的树形结构

#### GET /api/departments/list - 获取部门列表
返回所有启用部门的平铺列表（用于下拉选择）

#### GET /api/departments/{id} - 获取部门详情

#### POST /api/departments - 新增部门
```json
{
  "name": "技术部",
  "code": "TECH",
  "parentId": null,
  "level": 1,
  "sortOrder": 0
}
```

#### PUT /api/departments/{id} - 修改部门

#### DELETE /api/departments/{id} - 删除部门（软删除）

### 员工管理

#### GET /api/employees - 员工列表（分页+筛选）
Query参数: `page, size, name, departmentId, city, jobLevel, status, employeeNo`

#### GET /api/employees/{id} - 员工详情（含MongoDB扩展信息）

#### POST /api/employees - 新增员工
```json
{
  "name": "张三",
  "phone": "13800138000",
  "email": "zhangsan@ems.com",
  "jobLevel": "P5",
  "departmentId": 10,
  "city": "北京",
  "age": 28,
  "gender": "男",
  "maritalStatus": "已婚",
  "education": "本科",
  "school": "清华大学",
  "major": "计算机科学与技术",
  "salary": 15000
}
```

#### PUT /api/employees/{id} - 修改员工（仅更新非空字段）

#### DELETE /api/employees/{id} - 软删除员工

### 数据看板

#### GET /api/dashboard/summary - 看板概览统计

#### GET /api/dashboard/department-distribution - 部门人数分布

#### GET /api/dashboard/age-distribution - 年龄段分布

#### GET /api/dashboard/city-distribution - 城市分布

#### GET /api/dashboard/performance-distribution - 绩效等级分布

#### GET /api/dashboard/salary-distribution - 薪资范围分布

#### GET /api/dashboard/performance-trend - 绩效考核趋势

#### DELETE /api/dashboard/cache - 清除看板缓存

### 操作历史

#### GET /api/operation-logs - 操作日志列表（分页+筛选）
Query参数: `page, size, operationType, targetType, targetName, startDate, endDate`
