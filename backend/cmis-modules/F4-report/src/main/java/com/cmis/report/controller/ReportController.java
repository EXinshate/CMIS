package com.cmis.report.controller;

import com.cmis.common.api.PageResult;
import com.cmis.common.api.Result;
import com.cmis.report.dto.ReportRegisterDTO;
import com.cmis.report.dto.ReportVO;
import com.cmis.report.enums.ReportConclusion;
import com.cmis.report.service.ReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    /** 登记/录入检测报告 */
    @PostMapping
    public Result<ReportVO> register(@Valid @RequestBody ReportRegisterDTO dto) {
        return reportService.register(dto);
    }

    /** 获取检测报告详情 */
    @GetMapping("/{id}")
    public Result<ReportVO> get(@PathVariable Long id) {
        return reportService.getById(id);
    }

    /** 根据取样送检任务 ID 查询对应的检测报告 */
    @GetMapping("/by-sampling-task/{samplingTaskId}")
    public Result<ReportVO> getBySamplingTaskId(@PathVariable Long samplingTaskId) {
        return reportService.getBySamplingTaskId(samplingTaskId);
    }

    /** 分页查询检测报告列表 */
    @GetMapping
    public Result<PageResult<ReportVO>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long labId,
            @RequestParam(required = false) ReportConclusion conclusion,
            @RequestParam(required = false) String keyword) {
        return reportService.page(page, size, projectId, labId, conclusion, keyword);
    }
}