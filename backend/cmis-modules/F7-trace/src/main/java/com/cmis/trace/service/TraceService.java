package com.cmis.trace.service;

import com.cmis.common.api.Result;
import com.cmis.trace.dto.MaterialTraceVO;

/**
 * 质量追溯服务层接口
 */
public interface TraceService {

    /** 统一一键穿透追溯（支持：批号 / 验收单号 / 封条号 / 报告单号） */
    Result<MaterialTraceVO> trace(String keyword);
}