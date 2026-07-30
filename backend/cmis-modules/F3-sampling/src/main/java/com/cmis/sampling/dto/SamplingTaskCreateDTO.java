package com.cmis.sampling.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 手动/主动创建取样任务请求参数
 */
@Data
public class SamplingTaskCreateDTO {

    @NotNull(message = "关联进场验收单ID不能为空")
    private Long acceptanceOrderId;

    @NotNull(message = "关联材料ID不能为空")
    private Long materialId;

    @NotNull(message = "代表数量不能为空")
    @DecimalMin(value = "0.01", message = "代表数量必须大于0")
    private BigDecimal representativeQuantity;

    @NotEmpty(message = "抽样数量不能为空")
    private String sampleQuantity;

    @NotNull(message = "取样日期不能为空")
    private LocalDate samplingDate;

    private String remark;
}