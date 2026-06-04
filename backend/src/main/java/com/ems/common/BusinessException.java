package com.ems.common;

import lombok.Getter;

/**
 * Business exception with error code.
 * Thrown by service layer, caught by GlobalExceptionHandler.
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    /**
     * Pre-defined error codes
     */
    public static final int EMPLOYEE_NOT_FOUND = 40001;
    public static final int DUPLICATE_PHONE = 40002;
    public static final int DUPLICATE_EMAIL = 40003;
    public static final int DEPARTMENT_NOT_FOUND = 40004;
    public static final int DEPARTMENT_HAS_EMPLOYEES = 40005;
    public static final int INVALID_JOB_LEVEL = 40006;
    public static final int DUPLICATE_EMPLOYEE_NO = 40007;
}
