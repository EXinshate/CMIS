package com.cmis.acceptance.enums;

import lombok.Getter;

@Getter
public enum AcceptanceStatus {

    PENDING_AUDIT("待审核"),
    PASSED("已通过"),
    REJECTED("已退回");

    private final String description;

    AcceptanceStatus(String description) {
        this.description = description;
    }
}