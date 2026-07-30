package com.cmis.acceptance.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AcceptanceOrderAuditDTO {

    @NotNull(message = "审核结果不能为空 (true: 通过, false: 退回)")
    private Boolean pass;

    private String auditOpinion;
}