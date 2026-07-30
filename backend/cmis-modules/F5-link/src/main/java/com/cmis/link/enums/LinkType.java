package com.cmis.link.enums;

import lombok.Getter;

/**
 * 报告关联类型枚举
 */
@Getter
public enum LinkType {

    PRIMARY("主检测报告"),
    SUPPLEMENTARY("补充检测报告"),
    RECHECK("复检报告"),
    SAMPLING_BIND("抽检关联");

    private final String description;

    LinkType(String description) {
        this.description = description;
    }
}