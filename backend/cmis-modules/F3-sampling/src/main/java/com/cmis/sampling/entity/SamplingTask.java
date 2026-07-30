package com.cmis.sampling.entity;

import com.cmis.common.base.BaseEntity;
import com.cmis.sampling.enums.SamplingStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 取样送检任务实体表 (smp_sampling_task)
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Entity
@Table(name = "smp_sampling_task")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SamplingTask extends BaseEntity {

    /** 取样任务单号（如：SMP-20260725-0001） */
    @Column(nullable = false, unique = true, length = 64)
    private String taskNo;

    /** 关联进场验收单 ID (act_acceptance_order) */
    @Column(nullable = false)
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

    /** 代表数量（例如：100.00 吨） */
    @Column(precision = 12, scale = 2)
    private BigDecimal representativeQuantity;

    /** 抽样数量（例如：1 组 / 3 根） */
    @Column(length = 64)
    private String sampleQuantity;

    /** 计量单位 */
    @Column(length = 32)
    private String unit;

    /** 封样编号 / 二维码封条号 */
    @Column(length = 128)
    private String sealNo;

    /** 关联检测实验室 ID (bd_lab) */
    private Long labId;

    /** 检测实验室名称快照 */
    private String labName;

    /** 取样人 ID */
    private Long samplerId;

    /** 取样人姓名 */
    private String samplerName;

    /** 见证人姓名 */
    private String witnessName;

    /** 见证单位 */
    private String witnessUnit;

    /** 计划或实际取样日期 */
    private LocalDate samplingDate;

    /** 当前状态：PENDING_SAMPLE / SAMPLED / SENT / LAB_RECEIVED */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private SamplingStatus status;

    /** 备注说明 */
    @Column(length = 500)
    private String remark;
}