package com.cmis.recheck.enums;

import lombok.Getter;

/**
 * 复检流程状态枚举
 */
@Getter
public enum RecheckStatus {

    PENDING_RECHECK("待发起复检"),
    DOUBLE_SAMPLED("已加倍取样/封样"),
    SENT_RECHECK("已送复检"),
    CLOSED_PASSED("复检合格(准予使用)"),
    CLOSED_REJECTED("复检不合格(责令退场)");

    private final String description;

    RecheckStatus(String description) {
        this.description = description;
    }
}