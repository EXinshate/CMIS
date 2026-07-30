package com.cmis.recheck.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.time.LocalDate;

/**
 * 复检双倍取样与封样登记请求参数
 */
@Data
public class RecheckSealDTO {

    @NotEmpty(message = "复检封条号/封样编号不能为空")
    private String sealNo;

    @NotEmpty(message = "见证人姓名不能为空")
    private String witnessName;

    private String witnessUnit;

    private LocalDate samplingDate;

    private String remark;
}