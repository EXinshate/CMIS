package com.cmis.link.controller;

import com.cmis.common.api.PageResult;
import com.cmis.common.api.Result;
import com.cmis.security.CmisUserDetails;
import com.cmis.link.dto.ReportLinkCreateDTO;
import com.cmis.link.dto.ReportLinkVO;
import com.cmis.link.enums.LinkType;
import com.cmis.link.service.ReportLinkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/report-links")
@RequiredArgsConstructor
public class ReportLinkController {

    private final ReportLinkService linkService;

    /** 手动建立报告关联关系 */
    @PostMapping
    public Result<ReportLinkVO> create(
            @Valid @RequestBody ReportLinkCreateDTO dto,
            @AuthenticationPrincipal CmisUserDetails user) {
        Long userId = user != null ? user.getUserId() : 1L;
        String userName = user != null ? user.getUsername() : "admin";
        return linkService.createLink(dto, userId, userName);
    }

    /** 删除/解除关联关系 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        return linkService.removeLink(id);
    }

    /** 按检测报告 ID 查询所有关联条目 */
    @GetMapping("/by-report/{reportId}")
    public Result<List<ReportLinkVO>> listByReport(@PathVariable Long reportId) {
        return linkService.listByReportId(reportId);
    }

    /** 按进场验收单 ID 查询关联的所有报告 */
    @GetMapping("/by-acceptance/{acceptanceOrderId}")
    public Result<List<ReportLinkVO>> listByAcceptanceOrder(@PathVariable Long acceptanceOrderId) {
        return linkService.listByAcceptanceOrderId(acceptanceOrderId);
    }

    /** 按取样送检任务 ID 查询关联的所有报告 */
    @GetMapping("/by-sampling-task/{samplingTaskId}")
    public Result<List<ReportLinkVO>> listBySamplingTask(@PathVariable Long samplingTaskId) {
        return linkService.listBySamplingTaskId(samplingTaskId);
    }

    /** 分页条件查询关联记录 */
    @GetMapping
    public Result<PageResult<ReportLinkVO>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) LinkType linkType,
            @RequestParam(required = false) String keyword) {
        return linkService.page(page, size, projectId, linkType, keyword);
    }
}