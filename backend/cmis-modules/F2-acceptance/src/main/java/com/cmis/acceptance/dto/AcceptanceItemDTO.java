package com.cmis.acceptance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AcceptanceItemDTO {

    @NotNull(message = "材料ID不能为空")
    private Long materialId;

    @NotNull(message = "进场数量不能为空")
    @DecimalMin(value = "0.01", message = "进场数量必须大于0")
    private BigDecimal quantity;

    private String batchNo;

    private String certificateNo;
}