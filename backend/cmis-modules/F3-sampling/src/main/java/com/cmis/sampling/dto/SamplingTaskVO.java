package com.cmis.sampling.dto;

import com.cmis.sampling.enums.SamplingStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 取样任务展示对象 VO
 */
@Data
public class SamplingTaskVO {

    private Long id;

    private String taskNo;

    private Long acceptanceOrderId;

    private String acceptanceOrderNo;

    private Long projectId;

    private String projectName;

    private Long supplierId;

    private String supplierName;

    private Long materialId;

    private String materialName;

    private String specification;

    private String batchNo;

    private BigDecimal representativeQuantity;

    private String sampleQuantity;

    private String unit;

    private String sealNo;

    private Long labId;

    private String labName;

    private Long samplerId;

    private String samplerName;

    private String witnessName;

    private String witnessUnit;

    private LocalDate samplingDate;

    private SamplingStatus status;

    private String statusDesc;

    private String remark;

    private LocalDateTime createTime;
}