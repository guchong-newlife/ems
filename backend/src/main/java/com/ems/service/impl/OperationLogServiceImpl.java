package com.ems.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ems.dto.OperationLogQueryDTO;
import com.ems.entity.mybatis.OperationLog;
import com.ems.mapper.OperationLogMapper;
import com.ems.service.OperationLogService;
import com.ems.vo.OperationLogVO;
import com.ems.vo.PageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * Operation log service implementation.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OperationLogServiceImpl implements OperationLogService {

    private final OperationLogMapper operationLogMapper;

    @Override
    public PageResult<OperationLogVO> getOperationLogs(OperationLogQueryDTO query) {
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(query.getOperationType())) {
            wrapper.eq(OperationLog::getOperationType, query.getOperationType());
        }
        if (StringUtils.hasText(query.getTargetType())) {
            wrapper.eq(OperationLog::getTargetType, query.getTargetType());
        }
        if (StringUtils.hasText(query.getTargetName())) {
            wrapper.like(OperationLog::getTargetName, query.getTargetName());
        }
        if (query.getStartDate() != null) {
            wrapper.ge(OperationLog::getCreateTime, query.getStartDate());
        }
        if (query.getEndDate() != null) {
            wrapper.le(OperationLog::getCreateTime, query.getEndDate());
        }

        wrapper.orderByDesc(OperationLog::getCreateTime);

        Page<OperationLog> page = new Page<>(query.getPage(), query.getSize());
        IPage<OperationLog> result = operationLogMapper.selectPage(page, wrapper);

        var records = result.getRecords().stream()
                .map(this::toVO)
                .toList();

        return new PageResult<>(records, result.getTotal(), result.getCurrent(), result.getSize(), result.getPages());
    }

    private OperationLogVO toVO(OperationLog log) {
        OperationLogVO vo = new OperationLogVO();
        BeanUtils.copyProperties(log, vo);
        vo.setOperationTypeLabel(getOperationLabel(log.getOperationType()));
        return vo;
    }

    private String getOperationLabel(String type) {
        return switch (type) {
            case "CREATE" -> "新增";
            case "UPDATE" -> "修改";
            case "DELETE" -> "删除";
            default -> type;
        };
    }
}
