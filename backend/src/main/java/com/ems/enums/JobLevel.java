package com.ems.enums;

import lombok.Getter;

/**
 * Employee job level from P3 (lowest) to P12 (highest).
 */
@Getter
public enum JobLevel {

    P3("P3", "初级工程师"),
    P4("P4", "中级工程师"),
    P5("P5", "高级工程师"),
    P6("P6", "资深工程师"),
    P7("P7", "技术专家"),
    P8("P8", "高级技术专家"),
    P9("P9", "首席技术专家"),
    P10("P10", "技术总监/架构师"),
    P11("P11", "高级总监"),
    P12("P12", "副总裁/CTO");

    private final String code;
    private final String label;

    JobLevel(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public static JobLevel fromCode(String code) {
        for (JobLevel level : values()) {
            if (level.code.equalsIgnoreCase(code)) {
                return level;
            }
        }
        throw new IllegalArgumentException("Invalid job level: " + code);
    }
}
