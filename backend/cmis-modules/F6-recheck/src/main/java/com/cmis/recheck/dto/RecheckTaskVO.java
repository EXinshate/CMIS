package com.cmis.recheck.dto;

import com.cmis.recheck.enums.RecheckStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 复检任务视图展示对象 VO
 */
@Data
public class RecheckTaskVO {

    private Long id;

    private String recheckNo;

    private Long originalReportId;

    private String originalReportNo;

    private Long samplingTaskId;

    private Long acceptanceOrderId;

    private Long projectId;

    private String projectName;

    private Long supplierId;

    private String supplierName;

    private Long materialId;

    private String materialName;

    private String specification;

    private String batchNo;

    private BigDecimal representativeQuantity;

    private String doubleSampleQuantity;

    private String sealNo;

    private String witnessName;

    private String witnessUnit;

    private LocalDate samplingDate;

    private Long recheckLabId;

    private String recheckLabName;

    private String recheckReportNo;

    private String recheckResult;

    private String disposalOpinion;

    private Long handlerId;

    private String handlerName;

    private RecheckStatus status;

    private String statusDesc;

    private String remark;

    private LocalDateTime createTime;
}