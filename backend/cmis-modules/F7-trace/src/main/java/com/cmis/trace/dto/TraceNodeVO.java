package com.cmis.trace.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 追溯时间轴节点对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TraceNodeVO {

    /** 节点类型：ACCEPTANCE(进场验收) / SAMPLING(取样) / SEALING(封样) / REPORT(报告) / RECHECK(复检) */
    private String nodeType;

    /** 节点标题 */
    private String title;

    /** 节点发生时间 */
    private LocalDateTime eventTime;

    /** 责任人 / 经办人 */
    private String operator;

    /** 节点摘要/描述 */
    private String description;

    /** 状态标签说明（如：已通过/合格/不合格） */
    private String statusTag;
}