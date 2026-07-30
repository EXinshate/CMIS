package com.cmis.recheck.entity;

import com.cmis.common.base.BaseEntity;
import com.cmis.recheck.enums.RecheckStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 复检任务实体表 (rck_recheck_task)
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Entity
@Table(name = "rck_recheck_task")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecheckTask extends BaseEntity {

    /** 复检工单编号（如：RCK-20260726-0001） */
    @Column(nullable = false, unique = true, length = 64)
    private String recheckNo;

    /** 关联的首检不合格报告 ID (rpt_inspection_report) */
    @Column(nullable = false)
    private Long originalReportId;

    /** 首检报告编号快照 */
    private String originalReportNo;

    /** 关联的取样送检任务 ID */
    private Long samplingTaskId;

    /** 关联的进场验收单 ID */
    private Long acceptanceOrderId;

    /** 关联工程项目 ID */
    @Column(nullable = false)
    private Long projectId;

    /** 工程项目名称快照 */
    private String projectName;

    /** 关联供应商 ID */
    private Long supplierId;

    /** 供应商名称快照 */
    private String supplierName;

    /** 关联材料 ID */
    @Column(nullable = false)
    private Long materialId;

    /** 材料名称快照 */
    private String materialName;

    /** 规格型号 */
    private String specification;

    /** 生产/出厂批号 */
    @Column(length = 128)
    private String batchNo;

    /** 批次代表数量 */
    @Column(precision = 12, scale = 2)
    private BigDecimal representativeQuantity;

    /** 双倍取样数量（如：2组/6根） */
    private String doubleSampleQuantity;

    /** 复检封样编号 / 二维码封条号 */
    @Column(length = 128)
    private String sealNo;

    /** 见证人姓名 */
    private String witnessName;

    /** 见证单位 */
    private String witnessUnit;

    /** 复检取样日期 */
    private LocalDate samplingDate;

    /** 关联复检实验室 ID (bd_lab) */
    private Long recheckLabId;

    /** 复检实验室名称快照 */
    private String recheckLabName;

    /** 复检报告单号 */
    @Column(length = 64)
    private String recheckReportNo;

    /** 复检结果说明 */
    @Column(length = 500)
    private String recheckResult;

    /** 最终处置意见（如：准予使用、全批次退货退场） */
    @Column(length = 500)
    private String disposalOpinion;

    /** 经办人 ID */
    private Long handlerId;

    /** 经办人姓名 */
    private String handlerName;

    /** 当前复检状态 */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private RecheckStatus status;

    /** 备注说明 */
    @Column(length = 500)
    private String remark;
}