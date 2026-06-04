package com.ems.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ems.entity.mybatis.Employee;
import org.apache.ibatis.annotations.Mapper;

/**
 * Employee Mapper (MyBatis-Plus)
 */
@Mapper
public interface EmployeeMapper extends BaseMapper<Employee> {
}
