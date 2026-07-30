package com.cmis.sampling.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.time.LocalDate;

/**
 * 现场取样与封样登记请求参数
 */
@Data
public class SamplingSealDTO {

    @NotEmpty(message = "封样编号/二维码封条号不能为空")
    private String sealNo;

    @NotEmpty(message = "见证人姓名不能为空")
    private String witnessName;

    private String witnessUnit;

    private LocalDate samplingDate;

    private String remark;
}