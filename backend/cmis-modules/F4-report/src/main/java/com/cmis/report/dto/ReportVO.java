package com.cmis.report.dto;

import com.cmis.report.enums.ReportConclusion;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 检测报告视图展示对象 VO
 */
@Data
public class ReportVO {

    private Long id;

    private String reportNo;

    private Long samplingTaskId;

    private String samplingTaskNo;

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

    private Long labId;

    private String labName;

    private ReportConclusion conclusion;

    private String conclusionDesc;

    private LocalDate reportDate;

    private String testerName;

    private String approverName;

    private String fileUrl;

    private Boolean ocrExtracted;

    private String remark;

    private LocalDateTime createTime;
}