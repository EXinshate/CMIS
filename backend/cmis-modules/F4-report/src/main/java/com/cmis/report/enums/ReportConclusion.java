package com.cmis.report.enums;

import lombok.Getter;

/**
 * 检测报告结论枚举
 */
@Getter
public enum ReportConclusion {

    QUALIFIED("合格"),
    UNQUALIFIED("不合格"),
    PENDING("检测中");

    private final String description;

    ReportConclusion(String description) {
        this.description = description;
    }
}