package com.cmis.statistics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 月度检测趋势 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyTrendVO {

    /** 月份，格式: yyyy-MM */
    private String month;

    /** 当月进场单数 */
    private long acceptanceCount;

    /** 当月送检报告数 */
    private long reportCount;

    /** 当月不合格数 */
    private long unqualifiedCount;
}