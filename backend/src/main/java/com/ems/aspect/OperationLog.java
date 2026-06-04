package com.ems.aspect;

import java.lang.annotation.*;

/**
 * Custom annotation for auto operation logging.
 * Apply on controller methods to automatically record CRUD operations.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperationLog {

    /** Operation type: CREATE, UPDATE, DELETE */
    String operationType();

    /** Target entity type: EMPLOYEE, DEPARTMENT */
    String targetType();
}
