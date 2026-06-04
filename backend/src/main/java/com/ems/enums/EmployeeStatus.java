package com.ems.enums;

import lombok.Getter;

/**
 * Employee status.
 */
@Getter
public enum EmployeeStatus {

    ACTIVE(1, "在职"),
    RESIGNED(2, "离职"),
    SUSPENDED(3, "停职");

    private final int code;
    private final String label;

    EmployeeStatus(int code, String label) {
        this.code = code;
        this.label = label;
    }
}
