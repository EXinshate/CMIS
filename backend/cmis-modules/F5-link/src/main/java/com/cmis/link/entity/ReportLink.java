package com.cmis.link.entity;

import com.cmis.common.base.BaseEntity;
import com.cmis.link.enums.LinkType;
import jakarta.persistence.*;
import lombok.*;

/**
 * 报告关联关系实体表 (lnk_report_link)
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Entity
@Table(name = "lnk_report_link")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportLink extends BaseEntity {

    /** 关联的检测报告 ID (rpt_inspection_report) */
    @Column(nullable = false)
    private Long reportId;

    /** 检测报告编号快照 */
    private String reportNo;

    /** 关联的进场验收单 ID (act_acceptance_order) */
    private Long acceptanceOrderId;

    /** 进场验收单编号快照 */
    private String acceptanceOrderNo;

    /** 关联的取样送检任务 ID (smp_sampling_task) */
    private Long samplingTaskId;

    /** 取样送检任务单号快照 */
    private String samplingTaskNo;

    /** 关联工程项目 ID (bd_project) */
    @Column(nullable = false)
    private Long projectId;

    /** 工程项目名称快照 */
    private String projectName;

    /** 关联材料 ID (bd_material) */
    @Column(nullable = false)
    private Long materialId;

    /** 材料名称快照 */
    private String materialName;

    /** 关联类型：PRIMARY(主检测报告) / SUPPLEMENTARY(补充报告) / RECHECK(复检报告) / SAMPLING_BIND(抽检关联) */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private LinkType linkType;

    /** 绑定操作人 ID */
    private Long operatorId;

    /** 绑定操作人姓名 */
    private String operatorName;

    /** 备注说明 */
    @Column(length = 500)
    private String remark;
}