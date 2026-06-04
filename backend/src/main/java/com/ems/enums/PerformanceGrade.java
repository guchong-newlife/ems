package com.ems.enums;

import lombok.Getter;

/**
 * Performance review grades.
 * S: 95+ Outstanding
 * A: 85+ Excellent
 * B: 75+ Good
 * C: 60+ Needs Improvement
 * D: <60 Unsatisfactory
 */
@Getter
public enum PerformanceGrade {

    S("S", 95, "卓越"),
    A("A", 85, "优秀"),
    B("B", 75, "良好"),
    C("C", 60, "待改进"),
    D("D", 0, "不合格");

    private final String code;
    private final int minScore;
    private final String label;

    PerformanceGrade(String code, int minScore, String label) {
        this.code = code;
        this.minScore = minScore;
        this.label = label;
    }

    public static PerformanceGrade fromScore(double score) {
        for (PerformanceGrade grade : values()) {
            if (score >= grade.minScore) {
                return grade;
            }
        }
        return D;
    }
}
