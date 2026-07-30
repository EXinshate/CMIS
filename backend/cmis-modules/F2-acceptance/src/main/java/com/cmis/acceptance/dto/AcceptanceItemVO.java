package com.cmis.acceptance.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AcceptanceItemVO {
    private Long id;
    private Long materialId;
    private String materialName;
    private String specification;
    private BigDecimal quantity;
    private String unit;
    private String batchNo;
    private String certificateNo;
}