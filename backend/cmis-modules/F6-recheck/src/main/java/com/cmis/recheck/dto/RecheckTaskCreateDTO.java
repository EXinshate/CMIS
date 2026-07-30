package com.cmis.recheck.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 发起复检工单请求参数
 */
@Data
public class RecheckTaskCreateDTO {

    @NotNull(message = "关联的首检不合格报告ID不能为空")
    private Long originalReportId;

    @NotEmpty(message = "双倍取样数量说明不能为空 (例如: 2组/6根)")
    private String doubleSampleQuantity;

    private String remark;
}