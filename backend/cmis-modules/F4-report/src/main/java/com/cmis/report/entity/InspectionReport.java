package com.cmis.report.entity;

import com.cmis.common.base.BaseEntity;
import com.cmis.report.enums.ReportConclusion;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/**
 * 检测报告实体表 (rpt_inspection_report)
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Entity
@Table(name = "rpt_inspection_report")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InspectionReport extends BaseEntity {

    /** 报告编号（如：RPT-20260726-0001） */
    @Column(nullable = false, unique = true, length = 64)
    private String reportNo;

    /** 关联取样送检任务 ID (smp_sampling_task) */
    @Column(nullable = false)
    private Long samplingTaskId;

    /** 取样送检任务单号快照 */
    private String samplingTaskNo;

    /** 关联进场验收单 ID (act_acceptance_order) */
    private Long acceptanceOrderId;

    /** 进场验收单编号快照 */
    private String acceptanceOrderNo;

    /** 关联工程项目 ID (bd_project) */
    @Column(nullable = false)
    private Long projectId;

    /** 工程项目名称快照 */
    private String projectName;

    /** 关联供应商 ID (bd_supplier) */
    private Long supplierId;

    /** 供应商名称快照 */
    private String supplierName;

    /** 关联材料 ID (bd_material) */
    @Column(nullable = false)
    private Long materialId;

    /** 材料名称快照 */
    private String materialName;

    /** 规格型号 */
    private String specification;

    /** 生产/出厂批号 */
    @Column(length = 128)
    private String batchNo;

    /** 关联检测实验室 ID (bd_lab) */
    private Long labId;

    /** 检测实验室名称快照 */
    private String labName;

    /** 检测结论：QUALIFIED(合格) / UNQUALIFIED(不合格) / PENDING(检测中) */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ReportConclusion conclusion;

    /** 报告出具日期 */
    private LocalDate reportDate;

    /** 检验员姓名 */
    private String testerName;

    /** 批准人/审核人姓名 */
    private String approverName;

    /** 报告附件 URL (PDF 或图片路径) */
    @Column(length = 500)
    private String fileUrl;

    /** 是否已完成 OCR 字段智能识别 */
    @Column(nullable = false)
    @Builder.Default
    private Boolean ocrExtracted = false;

    /** 备注说明 */
    @Column(length = 500)
    private String remark;
}