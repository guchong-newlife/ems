# 开发文档编写 Skill

## Purpose
Guide the creation of technical documentation for the EMS codebase — API references, architecture decisions, module docs, and code comments following industry standards.

## When to Use
- Writing API documentation
- Documenting architecture decisions
- User says "dev docs", "开发文档", "documentation", "write docs"
- Creating module-level README files
- Adding code comments

## Document Types & Templates

### 1. API Documentation
Follow OpenAPI 3.0 style. Each endpoint documented with:

```markdown
## [Method] [Path]
**Description**: [One-line purpose]

### Request
| Parameter | Type | Required | Default | Description |
|-----------|------|----------|---------|-------------|
| page | Integer | No | 1 | Page number |
| size | Integer | No | 20 | Page size |

### Request Body (if applicable)
\`\`\`json
{
  "name": "张三",
  "phone": "13800138000"
}
\`\`\`

### Response
**Success (200)**:
\`\`\`json
{
  "code": 200,
  "message": "success",
  "data": { ... }
}
\`\`\`

### Error Codes
| Code | Message | Description |
|------|---------|-------------|
| 40001 | 员工不存在 | Employee ID not found |
| 40002 | 手机号已存在 | Duplicate phone number |
```

### 2. Architecture Decision Record (ADR)
```markdown
# ADR-[NNN]: [Title]
**Status**: Proposed / Accepted / Deprecated / Superseded
**Date**: YYYY-MM-DD
**Deciders**: [List]

## Context
[What is the problem? What forces are at play?]

## Decision
[What did we decide to do?]

## Alternatives Considered
| Alternative | Pros | Cons | Decision |
|-------------|------|------|----------|
| Option A | ... | ... | Rejected because... |
| Option B | ... | ... | **SELECTED** |

## Consequences
- Positive: [what becomes easier]
- Negative: [what trade-offs are made]
```

### 3. Module Documentation
```markdown
# Module: [Module Name]

## Purpose
[What this module does, in one paragraph]

## Package: `com.ems.[module]`

## Key Classes
| Class | Responsibility |
|-------|---------------|
| EmployeeController | REST endpoints for employee CRUD |
| EmployeeService | Business logic, dual-write orchestration |
| EmployeeMapper | MySQL data access |

## Data Flow
[Describe: Controller → Service → Mapper/Repository → Database]

## Dependencies
- Internal: [other modules used]
- External: [third-party libraries]
- Database: [tables/collections accessed]

## Configuration
| Property | Default | Description |
|----------|---------|-------------|
| ems.employee.max-page-size | 100 | Max records per page |
```

### 4. Code Comment Standards

**Java (Javadoc)**:
```java
/**
 * Updates employee information with dual-write to MySQL and MongoDB.
 * <p>
 * MySQL employee record is updated transactionally. MongoDB detail document
 * is updated asynchronously with retry on failure.
 *
 * @param id        employee ID (must exist)
 * @param updateDTO fields to update (null fields are ignored)
 * @return merged EmployeeDetailVO with updated data
 * @throws BusinessException if employee not found or phone duplicate
 */
public EmployeeDetailVO updateEmployee(Long id, EmployeeUpdateDTO updateDTO)
```

**TypeScript (JSDoc)**:
```typescript
/**
 * Fetches paginated employee list with optional filters.
 * @param params - Query parameters (page, size, name, departmentId, etc.)
 * @returns Paginated employee list
 * @throws ApiError with code and message on failure
 */
export async function getEmployeeList(params: EmployeeQueryParams): Promise<PageResult<EmployeeVO>>
```
