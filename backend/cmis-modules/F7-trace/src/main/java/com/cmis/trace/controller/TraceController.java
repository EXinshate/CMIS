package com.cmis.trace.controller;

import com.cmis.common.api.Result;
import com.cmis.trace.dto.MaterialTraceVO;
import com.cmis.trace.service.TraceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trace")
@RequiredArgsConstructor
public class TraceController {

    private final TraceService traceService;

    /** 全生命周期一码追溯检索 */
    @GetMapping("/search")
    public Result<MaterialTraceVO> trace(@RequestParam String keyword) {
        return traceService.trace(keyword);
    }
}