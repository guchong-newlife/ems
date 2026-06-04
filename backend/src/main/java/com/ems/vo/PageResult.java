package com.ems.vo;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Generic paginated response.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {

    /** Data records for current page */
    private List<T> records;

    /** Total number of records */
    private long total;

    /** Current page number */
    private long page;

    /** Page size */
    private long size;

    /** Total pages */
    private long pages;

    /**
     * Convert from MyBatis-Plus IPage.
     */
    public static <T> PageResult<T> from(IPage<T> page) {
        return new PageResult<>(
                page.getRecords(),
                page.getTotal(),
                page.getCurrent(),
                page.getSize(),
                page.getPages()
        );
    }

    /**
     * Convert from Spring Data MongoDB Page.
     */
    public static <T> PageResult<T> from(Page<T> page) {
        return new PageResult<>(
                page.getContent(),
                page.getTotalElements(),
                page.getNumber() + 1,
                page.getSize(),
                page.getTotalPages()
        );
    }
}
