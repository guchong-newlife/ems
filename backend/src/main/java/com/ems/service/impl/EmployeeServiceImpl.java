package com.ems.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ems.common.BusinessException;
import com.ems.dto.EmployeeCreateDTO;
import com.ems.dto.EmployeeQueryDTO;
import com.ems.dto.EmployeeUpdateDTO;
import com.ems.entity.mongo.EmployeeDetail;
import com.ems.entity.mongo.PerformanceReview;
import com.ems.entity.mongo.SalaryRecord;
import com.ems.entity.mybatis.Department;
import com.ems.entity.mybatis.Employee;
import com.ems.mapper.DepartmentMapper;
import com.ems.mapper.EmployeeMapper;
import com.ems.repository.EmployeeDetailRepo;
import com.ems.repository.PerformanceReviewRepo;
import com.ems.repository.SalaryRecordRepo;
import com.ems.service.EmployeeService;
import com.ems.vo.EmployeeDetailVO;
import com.ems.vo.EmployeeVO;
import com.ems.vo.PageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;

/**
 * Employee service implementation.
 * Handles dual-write to MySQL (basic info) and MongoDB (detail/performance/salary).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeMapper employeeMapper;
    private final DepartmentMapper departmentMapper;
    private final EmployeeDetailRepo detailRepo;
    private final PerformanceReviewRepo performanceRepo;
    private final SalaryRecordRepo salaryRepo;

    @Override
    public PageResult<EmployeeVO> getEmployeeList(EmployeeQueryDTO query) {
        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(query.getName())) {
            wrapper.like(Employee::getName, query.getName());
        }
        if (query.getDepartmentId() != null) {
            wrapper.eq(Employee::getDepartmentId, query.getDepartmentId());
        }
        if (StringUtils.hasText(query.getCity())) {
            wrapper.eq(Employee::getCity, query.getCity());
        }
        if (StringUtils.hasText(query.getJobLevel())) {
            wrapper.eq(Employee::getJobLevel, query.getJobLevel());
        }
        if (query.getStatus() != null) {
            wrapper.eq(Employee::getStatus, query.getStatus());
        }
        if (StringUtils.hasText(query.getEmployeeNo())) {
            wrapper.eq(Employee::getEmployeeNo, query.getEmployeeNo());
        }

        wrapper.orderByDesc(Employee::getCreateTime);

        Page<Employee> page = new Page<>(query.getPage(), query.getSize());
        IPage<Employee> result = employeeMapper.selectPage(page, wrapper);

        // Convert to VOs with department names
        var records = result.getRecords().stream()
                .map(this::toEmployeeVO)
                .toList();

        return new PageResult<>(records, result.getTotal(), result.getCurrent(), result.getSize(), result.getPages());
    }

    @Override
    public EmployeeDetailVO getEmployeeDetail(Long id) {
        Employee emp = employeeMapper.selectById(id);
        if (emp == null) {
            throw new BusinessException(BusinessException.EMPLOYEE_NOT_FOUND, "员工不存在");
        }

        EmployeeDetailVO vo = new EmployeeDetailVO();
        // Copy basic info
        BeanUtils.copyProperties(emp, vo);
        vo.setStatusLabel(getStatusLabel(emp.getStatus()));

        // Department info
        if (emp.getDepartmentId() != null) {
            Department dept = departmentMapper.selectById(emp.getDepartmentId());
            if (dept != null) {
                vo.setDepartmentName(dept.getName());
            }
        }

        // MongoDB detail
        detailRepo.findByEmployeeId(id).ifPresent(detail -> {
            vo.setAge(detail.getAge());
            vo.setGender(detail.getGender());
            vo.setMaritalStatus(detail.getMaritalStatus());
            vo.setEducation(detail.getEducation());
            vo.setSchool(detail.getSchool());
            vo.setMajor(detail.getMajor());
            vo.setGraduationDate(detail.getGraduationDate());
            vo.setHomeAddress(detail.getHomeAddress());
            vo.setEmergencyContact(detail.getEmergencyContact());
            vo.setEntryDate(detail.getEntryDate());
            vo.setJobLevelHistory(detail.getJobLevelHistory());
            vo.setSalary(detail.getSalary());
        });

        // Recent performance
        var perfPage = performanceRepo.findByEmployeeIdOrderByReviewDateDesc(
                id, PageRequest.of(0, 1));
        vo.setRecentPerformance(perfPage.hasContent() ? perfPage.getContent().get(0) : null);

        // Recent salary
        var salaryOpt = salaryRepo.findTopByEmployeeIdOrderByEffectiveDateDesc(id);
        vo.setRecentSalary(salaryOpt.orElse(null));

        return vo;
    }

    @Override
    @Transactional
    public EmployeeDetailVO createEmployee(EmployeeCreateDTO dto) {
        // Check duplicate phone
        if (StringUtils.hasText(dto.getPhone())) {
            Long count = employeeMapper.selectCount(
                    new LambdaQueryWrapper<Employee>().eq(Employee::getPhone, dto.getPhone()));
            if (count > 0) {
                throw new BusinessException(BusinessException.DUPLICATE_PHONE, "手机号已存在");
            }
        }

        // Generate employee number
        String employeeNo = generateEmployeeNo();

        // 1. Save MySQL employee
        Employee emp = new Employee();
        BeanUtils.copyProperties(dto, emp);
        emp.setEmployeeNo(employeeNo);
        emp.setStatus(1);
        employeeMapper.insert(emp);

        // 2. Save MongoDB detail (async)
        saveEmployeeDetail(emp.getId(), dto, emp.getName());

        log.info("Employee created: id={}, name={}, no={}", emp.getId(), emp.getName(), employeeNo);
        return getEmployeeDetail(emp.getId());
    }

    @Override
    @Transactional
    public EmployeeDetailVO updateEmployee(Long id, EmployeeUpdateDTO dto) {
        Employee emp = employeeMapper.selectById(id);
        if (emp == null) {
            throw new BusinessException(BusinessException.EMPLOYEE_NOT_FOUND, "员工不存在");
        }

        // Check duplicate phone (exclude self)
        if (StringUtils.hasText(dto.getPhone()) && !dto.getPhone().equals(emp.getPhone())) {
            Long count = employeeMapper.selectCount(
                    new LambdaQueryWrapper<Employee>()
                            .eq(Employee::getPhone, dto.getPhone())
                            .ne(Employee::getId, id));
            if (count > 0) {
                throw new BusinessException(BusinessException.DUPLICATE_PHONE, "手机号已存在");
            }
        }

        // Update MySQL fields (only non-null)
        if (StringUtils.hasText(dto.getName())) emp.setName(dto.getName());
        if (StringUtils.hasText(dto.getPhone())) emp.setPhone(dto.getPhone());
        if (StringUtils.hasText(dto.getEmail())) emp.setEmail(dto.getEmail());
        if (StringUtils.hasText(dto.getJobLevel())) emp.setJobLevel(dto.getJobLevel());
        if (dto.getDepartmentId() != null) emp.setDepartmentId(dto.getDepartmentId());
        if (StringUtils.hasText(dto.getCity())) emp.setCity(dto.getCity());
        if (dto.getStatus() != null) emp.setStatus(dto.getStatus());

        employeeMapper.updateById(emp);

        // Update MongoDB detail fields (async)
        updateEmployeeDetailAsync(emp.getId(), dto);

        log.info("Employee updated: id={}, name={}", id, emp.getName());
        return getEmployeeDetail(id);
    }

    @Override
    @Transactional
    public void deleteEmployee(Long id) {
        Employee emp = employeeMapper.selectById(id);
        if (emp == null) {
            throw new BusinessException(BusinessException.EMPLOYEE_NOT_FOUND, "员工不存在");
        }
        // Soft delete: set status to Resigned
        emp.setStatus(2);
        employeeMapper.updateById(emp);
        log.info("Employee soft-deleted: id={}, name={}", id, emp.getName());
    }

    // ---- Private helpers ----

    private String generateEmployeeNo() {
        String year = String.valueOf(LocalDate.now().getYear());
        Long maxId = employeeMapper.selectCount(null) + 1;
        return "EMP" + year + String.format("%05d", maxId);
    }

    @Async("mongoAsyncExecutor")
    public void saveEmployeeDetail(Long employeeId, EmployeeCreateDTO dto, String employeeName) {
        EmployeeDetail detail = EmployeeDetail.builder()
                .employeeId(employeeId)
                .age(dto.getAge())
                .gender(dto.getGender())
                .maritalStatus(dto.getMaritalStatus())
                .education(dto.getEducation())
                .school(dto.getSchool())
                .major(dto.getMajor())
                .graduationDate(dto.getGraduationDate())
                .homeAddress(dto.getHomeAddress())
                .emergencyContact(new EmployeeDetail.EmergencyContact(
                        dto.getEmergencyName(),
                        dto.getEmergencyRelation(),
                        dto.getEmergencyPhone()))
                .city(dto.getCity())
                .entryDate(dto.getEntryDate())
                .jobLevelHistory(new ArrayList<>())
                .salary(dto.getSalary())
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();

        // Add initial job level history entry
        EmployeeDetail.JobLevelHistory history = EmployeeDetail.JobLevelHistory.builder()
                .level(dto.getJobLevel())
                .effectiveDate(dto.getEntryDate() != null ? dto.getEntryDate() : LocalDate.now())
                .reason("入职定级")
                .build();
        detail.getJobLevelHistory().add(history);

        detailRepo.save(detail);
        log.debug("Employee detail saved to MongoDB: employeeId={}", employeeId);
    }

    @Async("mongoAsyncExecutor")
    public void updateEmployeeDetailAsync(Long employeeId, EmployeeUpdateDTO dto) {
        Optional<EmployeeDetail> opt = detailRepo.findByEmployeeId(employeeId);
        if (opt.isEmpty()) return;

        EmployeeDetail detail = opt.get();
        if (dto.getAge() != null) detail.setAge(dto.getAge());
        if (StringUtils.hasText(dto.getGender())) detail.setGender(dto.getGender());
        if (StringUtils.hasText(dto.getMaritalStatus())) detail.setMaritalStatus(dto.getMaritalStatus());
        if (StringUtils.hasText(dto.getEducation())) detail.setEducation(dto.getEducation());
        if (StringUtils.hasText(dto.getSchool())) detail.setSchool(dto.getSchool());
        if (StringUtils.hasText(dto.getMajor())) detail.setMajor(dto.getMajor());
        if (StringUtils.hasText(dto.getHomeAddress())) detail.setHomeAddress(dto.getHomeAddress());
        if (dto.getEmergencyName() != null || dto.getEmergencyRelation() != null || dto.getEmergencyPhone() != null) {
            var ec = detail.getEmergencyContact() != null ? detail.getEmergencyContact() : new EmployeeDetail.EmergencyContact();
            if (dto.getEmergencyName() != null) ec.setName(dto.getEmergencyName());
            if (dto.getEmergencyRelation() != null) ec.setRelation(dto.getEmergencyRelation());
            if (dto.getEmergencyPhone() != null) ec.setPhone(dto.getEmergencyPhone());
            detail.setEmergencyContact(ec);
        }
        if (dto.getSalary() != null) detail.setSalary(dto.getSalary());
        detail.setUpdateTime(LocalDateTime.now());

        detailRepo.save(detail);
        log.debug("Employee detail updated in MongoDB: employeeId={}", employeeId);
    }

    private EmployeeVO toEmployeeVO(Employee emp) {
        EmployeeVO vo = new EmployeeVO();
        BeanUtils.copyProperties(emp, vo);
        vo.setStatusLabel(getStatusLabel(emp.getStatus()));

        // Department name
        if (emp.getDepartmentId() != null) {
            Department dept = departmentMapper.selectById(emp.getDepartmentId());
            if (dept != null) {
                vo.setDepartmentName(dept.getName());
            }
        }
        return vo;
    }

    private String getStatusLabel(Integer status) {
        return switch (status) {
            case 1 -> "在职";
            case 2 -> "离职";
            case 3 -> "停职";
            default -> "未知";
        };
    }
}
