package com.ems.common;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * Base pagination request.
 * Extended by query DTOs that need pagination.
 */
@Data
public class PageRequest {

    @Min(value = 1, message = "页码最小为1")
    private Integer page = 1;

    @Min(value = 1, message = "每页至少1条")
    @Max(value = 100, message = "每页最多100条")
    private Integer size = 20;

    public long getOffset() {
        return (long) (page - 1) * size;
    }
}
