package com.cmis.recheck.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 录入复检结果并闭环处理请求参数
 */
@Data
public class RecheckCompleteDTO {

    @NotNull(message = "复检结果判定不能为空 (true: 复检合格, false: 复检仍不合格)")
    private Boolean pass;

    @NotEmpty(message = "复检报告单号不能为空")
    private String recheckReportNo;

    private String recheckResult;

    @NotEmpty(message = "最终处置意见不能为空 (如: 准予使用 / 责令退货退场)")
    private String disposalOpinion;

    private String remark;
}