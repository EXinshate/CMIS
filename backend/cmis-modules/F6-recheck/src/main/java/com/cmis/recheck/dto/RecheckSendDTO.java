package com.cmis.recheck.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 发送送复检请求参数
 */
@Data
public class RecheckSendDTO {

    @NotNull(message = "复检实验室ID不能为空")
    private Long recheckLabId;

    private String remark;
}