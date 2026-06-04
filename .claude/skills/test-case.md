# 测试用例编写 Skill

## Purpose
Guide comprehensive test case design for EMS features — unit tests, integration tests, and E2E tests following industry best practices.

## When to Use
- Writing tests for any feature
- User says "test cases", "测试用例", "write tests", "单元测试"
- Before releasing a feature
- When reviewing code for test coverage

## Test Case Template

```markdown
| ID | TC-{MODULE}-{NNN} |
|----|--------------------|
| **Module** | Employee Management |
| **Feature** | Create Employee |
| **Priority** | P0 (Critical) / P1 (High) / P2 (Medium) |
| **Precondition** | Department tree loaded, no employee with same phone |
| **Test Data** | See test fixtures |
| **Steps** | 1. POST /api/employees with valid body |
| | 2. Verify MySQL employee record created |
| | 3. Verify MongoDB employee_detail created |
| | 4. Verify operation_log recorded |
| **Expected** | HTTP 200, employee_id returned, operation_log type=CREATE |

### Edge Cases
| Case | Input | Expected |
|------|-------|----------|
| Duplicate phone | Existing phone number | 40002 error |
| Missing required field | name=null | 400 validation error |
| Invalid department | departmentId=99999 | 40003 error |
| XSS injection | name="<script>alert(1)</script>" | Sanitized save |
| Very long name | name=200 chars | 400 validation error |
```

## Backend Test Patterns

### Unit Test (JUnit 5 + Mockito)
```java
@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock EmployeeMapper employeeMapper;
    @Mock EmployeeDetailRepo detailRepo;
    @InjectMocks EmployeeServiceImpl employeeService;

    @Test
    void shouldCreateEmployeeAndDetail() {
        // Given
        EmployeeCreateDTO dto = buildCreateDTO();
        when(employeeMapper.insert(any())).thenReturn(1);

        // When
        EmployeeDetailVO result = employeeService.createEmployee(dto);

        // Then
        assertThat(result.getName()).isEqualTo(dto.getName());
        verify(detailRepo).save(any());
    }

    @Test
    void shouldThrowWhenPhoneDuplicate() {
        when(employeeMapper.selectCount(any())).thenReturn(1L);
        assertThrows(BusinessException.class,
            () -> employeeService.createEmployee(buildCreateDTO()));
    }
}
```

### Integration Test (Testcontainers)
```java
@SpringBootTest
@Testcontainers
class EmployeeControllerIT {

    @Container static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0");
    @Container static MongoDBContainer mongo = new MongoDBContainer("mongo:6.0");

    @Autowired TestRestTemplate restTemplate;

    @Test
    void shouldReturnPaginatedEmployees() {
        ResponseEntity<Result<PageResult<EmployeeVO>>> response =
            restTemplate.exchange("/api/employees?page=1&size=20", ...);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getData().getRecords()).isNotEmpty();
    }
}
```

## Frontend Test Patterns

### Component Test (Vitest + Vue Test Utils)
```typescript
describe('EmployeeForm.vue', () => {
  it('should validate required fields', async () => {
    const wrapper = mount(EmployeeForm, {
      props: { visible: true, mode: 'add' }
    })
    await wrapper.find('button[type="submit"]').trigger('click')
    expect(wrapper.find('.el-form-item__error').exists()).toBe(true)
  })

  it('should emit submit event with form data', async () => {
    const wrapper = mount(EmployeeForm, { props: { visible: true } })
    await wrapper.find('input[name="name"]').setValue('张三')
    await wrapper.find('button[type="submit"]').trigger('click')
    expect(wrapper.emitted('submit')[0][0].name).toBe('张三')
  })
})
```

### E2E Test (Playwright)
```typescript
test('should create and delete an employee', async ({ page }) => {
  await page.goto('/employees')
  await page.click('button:has-text("新增员工")')
  await page.fill('input[name="name"]', '测试员工')
  await page.click('button:has-text("确认")')
  await expect(page.locator('.el-message--success')).toBeVisible()
  await page.click('button:has-text("删除")')
  await page.click('button:has-text("确定")')
  await expect(page.locator('text=测试员工')).not.toBeVisible()
})
```

## Key Test Scenarios for EMS

### Employee Management
- Create with all fields → success
- Create with only required fields → success
- Create with duplicate phone → error
- Update basic info → operation log recorded
- Update detail info → MongoDB updated
- Delete (soft) → status=2, still in DB
- Pagination → correct page returned
- Search by name → partial match results
- Filter by department → only matching results
- Filter by city → only matching results

### Dashboard
- All charts render with data → no errors
- No data scenario → empty state shown
- Cache hit → fast response (<100ms)
- Cache miss → data still returns correctly

### Operation History
- Create operation logged → appears in history
- Update operation logged → old/new data captured
- Delete operation logged → appears in history
- Date range filter → correct range returned
- Empty history → empty state shown
