package com.cmis.report.dto;

import com.cmis.report.enums.ReportConclusion;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * 实验室检测报告登记/录入请求参数
 */
@Data
public class ReportRegisterDTO {

    @NotNull(message = "关联取样任务ID不能为空")
    private Long samplingTaskId;

    @NotEmpty(message = "报告编号不能为空")
    private String reportNo;

    @NotNull(message = "检测结论不能为空")
    private ReportConclusion conclusion;

    @NotNull(message = "报告出具日期不能为空")
    private LocalDate reportDate;

    private String testerName;

    private String approverName;

    private String fileUrl;

    private String remark;
}