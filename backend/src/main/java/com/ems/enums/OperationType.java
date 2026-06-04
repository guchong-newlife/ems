package com.ems.enums;

/**
 * Operation log types.
 */
public enum OperationType {
    CREATE("新增"),
    UPDATE("修改"),
    DELETE("删除");

    private final String label;

    OperationType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
