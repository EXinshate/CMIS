package com.cmis.sampling.enums;

import lombok.Getter;

@Getter
public enum SamplingStatus {

    PENDING_SAMPLE("待取样"),
    SAMPLED("已取样/已封样"),
    SENT("已送检"),
    LAB_RECEIVED("实验室已接收");

    private final String description;

    SamplingStatus(String description) {
        this.description = description;
    }
}