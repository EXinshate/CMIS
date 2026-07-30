package com.cmis.acceptance.dto;

import com.cmis.acceptance.enums.AcceptanceStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class AcceptanceOrderVO {
    private Long id;
    private String orderNo;
    private Long projectId;
    private String projectName;
    private Long supplierId;
    private String supplierName;
    private LocalDate acceptanceDate;
    private Long inspectorId;
    private String inspectorName;
    private AcceptanceStatus status;
    private String statusDesc;
    private Long auditorId;
    private String auditorName;
    private String auditOpinion;
    private String remark;
    private LocalDateTime createdDate;
    private List<AcceptanceItemVO> items;
}