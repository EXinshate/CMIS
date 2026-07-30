package com.cmis.link.dto;

import com.cmis.link.enums.LinkType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 创建报告关联关系请求参数
 */
@Data
public class ReportLinkCreateDTO {

    @NotNull(message = "检测报告ID不能为空")
    private Long reportId;

    private Long acceptanceOrderId;

    private Long samplingTaskId;

    @NotNull(message = "关联类型不能为空")
    private LinkType linkType;

    private String remark;
}