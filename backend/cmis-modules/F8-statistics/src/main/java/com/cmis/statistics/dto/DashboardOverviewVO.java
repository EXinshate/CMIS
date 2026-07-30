package com.cmis.statistics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 数据驾驶舱全局概览看板 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardOverviewVO {

    /** 累计进场验收单总数 */
    private long totalAcceptanceOrders;

    /** 累计取样送检任务数 */
    private long totalSamplingTasks;

    /** 累计检测报告总数 */
    private long totalReports;

    /** 检验合格报告数 */
    private long qualifiedReports;

    /** 检验不合格报告数 */
    private long unqualifiedReports;

    /** 综合首检合格率（例如：98.50%） */
    private BigDecimal passRate;

    /** 发起复检工单数 */
    private long totalRecheckTasks;
}