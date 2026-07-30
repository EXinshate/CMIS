package com.cmis.acceptance.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class AcceptanceOrderCreateDTO {

    @NotNull(message = "工程项目不能为空")
    private Long projectId;

    @NotNull(message = "供应商不能为空")
    private Long supplierId;

    @NotNull(message = "进场/验收日期不能为空")
    private LocalDate acceptanceDate;

    private String remark;

    @NotEmpty(message = "进场材料明细不能为空")
    @Valid
    private List<AcceptanceItemDTO> items;
}