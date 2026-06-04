-- ============================================
-- Flyway Migration V1: Initial Schema
-- Creates department, employee, operation_log tables
-- ============================================

-- Department table
CREATE TABLE IF NOT EXISTS `department` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '部门ID',
    `name` VARCHAR(50) NOT NULL COMMENT '部门名称',
    `code` VARCHAR(20) NOT NULL COMMENT '部门编码',
    `parent_id` BIGINT DEFAULT NULL COMMENT '上级部门ID',
    `level` TINYINT NOT NULL COMMENT '部门级别: 1=一级, 2=二级, 3=三级',
    `manager_id` BIGINT DEFAULT NULL COMMENT '部门负责人ID',
    `sort_order` INT DEFAULT 0 COMMENT '排序序号',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 1=启用, 0=禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_level` (`level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='部门表';

ALTER TABLE `department`
    ADD CONSTRAINT `fk_department_parent`
    FOREIGN KEY (`parent_id`) REFERENCES `department` (`id`) ON DELETE SET NULL;

-- Employee table
CREATE TABLE IF NOT EXISTS `employee` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '员工ID',
    `employee_no` VARCHAR(20) NOT NULL COMMENT '工号',
    `name` VARCHAR(50) NOT NULL COMMENT '姓名',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `job_level` VARCHAR(10) NOT NULL COMMENT '职级: P3-P12',
    `department_id` BIGINT NOT NULL COMMENT '所属部门ID',
    `city` VARCHAR(50) NOT NULL COMMENT '入职城市',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1=在职, 2=离职, 3=停职',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_employee_no` (`employee_no`),
    KEY `idx_department_id` (`department_id`),
    KEY `idx_city` (`city`),
    KEY `idx_job_level` (`job_level`),
    KEY `idx_name` (`name`),
    KEY `idx_phone` (`phone`),
    KEY `idx_status` (`status`),
    CONSTRAINT `fk_employee_department` FOREIGN KEY (`department_id`) REFERENCES `department` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='员工基本信息表';

-- Operation log table
CREATE TABLE IF NOT EXISTS `operation_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `operation_type` VARCHAR(20) NOT NULL COMMENT '操作类型: CREATE, UPDATE, DELETE',
    `target_type` VARCHAR(50) NOT NULL COMMENT '目标类型: EMPLOYEE, DEPARTMENT',
    `target_id` BIGINT NOT NULL COMMENT '目标ID',
    `target_name` VARCHAR(100) DEFAULT NULL COMMENT '目标名称',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '操作描述',
    `old_data` TEXT DEFAULT NULL COMMENT '变更前数据(JSON)',
    `new_data` TEXT DEFAULT NULL COMMENT '变更后数据(JSON)',
    `operator` VARCHAR(50) DEFAULT 'SYSTEM' COMMENT '操作人',
    `ip_address` VARCHAR(45) DEFAULT NULL COMMENT '操作IP',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (`id`),
    KEY `idx_target` (`target_type`, `target_id`),
    KEY `idx_operation_type` (`operation_type`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';
