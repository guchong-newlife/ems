package com.ems.aspect;

import cn.hutool.json.JSONUtil;
import com.ems.entity.mybatis.Employee;
import com.ems.mapper.EmployeeMapper;
import com.ems.mapper.OperationLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * AOP aspect that auto-records operation logs for methods annotated with @OperationLog.
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final OperationLogMapper operationLogMapper;
    private final EmployeeMapper employeeMapper;
    private final HttpServletRequest request;

    @Around("@annotation(opLog)")
    public Object around(ProceedingJoinPoint joinPoint, com.ems.aspect.OperationLog opLog) throws Throwable {
        Object[] args = joinPoint.getArgs();
        Long targetId = findTargetId(args);
        String oldData = null;
        String targetName = null;

        // Capture old data before execution (for UPDATE and DELETE)
        if ("UPDATE".equals(opLog.operationType()) || "DELETE".equals(opLog.operationType())) {
            if ("EMPLOYEE".equals(opLog.targetType()) && targetId != null) {
                Employee emp = employeeMapper.selectById(targetId);
                if (emp != null) {
                    oldData = JSONUtil.toJsonStr(emp);
                    targetName = emp.getName();
                }
            }
        }

        // Execute the actual method
        Object result = joinPoint.proceed();

        // Capture new data after execution
        String newData = null;
        if ("CREATE".equals(opLog.operationType()) || "UPDATE".equals(opLog.operationType())) {
            if ("EMPLOYEE".equals(opLog.targetType()) && targetId != null) {
                Employee emp = employeeMapper.selectById(targetId);
                if (emp != null) {
                    newData = JSONUtil.toJsonStr(emp);
                    if (targetName == null) {
                        targetName = emp.getName();
                    }
                }
            }
        }

        // Build and save operation log entity
        com.ems.entity.mybatis.OperationLog logEntry = new com.ems.entity.mybatis.OperationLog();
        logEntry.setOperationType(opLog.operationType());
        logEntry.setTargetType(opLog.targetType());
        logEntry.setTargetId(targetId != null ? targetId : 0L);
        logEntry.setTargetName(targetName);
        logEntry.setDescription(buildDescription(opLog, targetName));
        logEntry.setOldData(oldData);
        logEntry.setNewData(newData);
        logEntry.setOperator("SYSTEM");
        logEntry.setIpAddress(getClientIp());
        logEntry.setCreateTime(LocalDateTime.now());

        operationLogMapper.insert(logEntry);
        return result;
    }

    private Long findTargetId(Object[] args) {
        for (Object arg : args) {
            if (arg instanceof Long) {
                return (Long) arg;
            }
        }
        return null;
    }

    private String buildDescription(com.ems.aspect.OperationLog op, String targetName) {
        String entity = "EMPLOYEE".equals(op.targetType()) ? "员工" : "部门";
        String action = switch (op.operationType()) {
            case "CREATE" -> "新增";
            case "UPDATE" -> "修改";
            case "DELETE" -> "删除";
            default -> op.operationType();
        };
        return action + entity + (targetName != null ? "【" + targetName + "】" : "");
    }

    private String getClientIp() {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
