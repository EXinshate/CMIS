package com.cmis.sampling.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 样品发送送检请求参数
 */
@Data
public class SamplingSendDTO {

    @NotNull(message = "检测实验室ID不能为空")
    private Long labId;

    private String remark;
}