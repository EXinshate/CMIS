package com.cmis.link.dto;

import com.cmis.link.enums.LinkType;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 报告关联关系视图展示对象 VO
 */
@Data
public class ReportLinkVO {

    private Long id;

    private Long reportId;

    private String reportNo;

    private Long acceptanceOrderId;

    private String acceptanceOrderNo;

    private Long samplingTaskId;

    private String samplingTaskNo;

    private Long projectId;

    private String projectName;

    private Long materialId;

    private String materialName;

    private LinkType linkType;

    private String linkTypeDesc;

    private Long operatorId;

    private String operatorName;

    private String remark;

    private LocalDateTime createTime;
}