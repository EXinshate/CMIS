package com.cmis.recheck.controller;

import com.cmis.common.api.PageResult;
import com.cmis.common.api.Result;
import com.cmis.security.CmisUserDetails;
import com.cmis.recheck.dto.*;
import com.cmis.recheck.enums.RecheckStatus;
import com.cmis.recheck.service.RecheckService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recheck/tasks")
@RequiredArgsConstructor
public class RecheckController {

    private final RecheckService recheckService;

    /** 对首检不合格报告发起复检工单 */
    @PostMapping
    public Result<RecheckTaskVO> create(
            @Valid @RequestBody RecheckTaskCreateDTO dto,
            @AuthenticationPrincipal CmisUserDetails user) {
        Long userId = user != null ? user.getUserId() : 1L;
        String userName = user != null ? user.getUsername() : "admin";
        return recheckService.createRecheck(dto, userId, userName);
    }

    /** 获取复检工单详情 */
    @GetMapping("/{id}")
    public Result<RecheckTaskVO> get(@PathVariable Long id) {
        return recheckService.getById(id);
    }

    /** 根据首检报告 ID 查询对应的复检工单 */
    @GetMapping("/by-report/{originalReportId}")
    public Result<RecheckTaskVO> getByOriginalReportId(@PathVariable Long originalReportId) {
        return recheckService.getByOriginalReportId(originalReportId);
    }

    /** 分页查询复检工单 */
    @GetMapping
    public Result<PageResult<RecheckTaskVO>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) RecheckStatus status,
            @RequestParam(required = false) String keyword) {
        return recheckService.page(page, size, projectId, status, keyword);
    }

    /** 登记双倍取样与封样信息 */
    @PutMapping("/{id}/seal")
    public Result<RecheckTaskVO> seal(
            @PathVariable Long id,
            @Valid @RequestBody RecheckSealDTO dto) {
        return recheckService.sealDoubleSample(id, dto);
    }

    /** 发送送复检 */
    @PutMapping("/{id}/send")
    public Result<RecheckTaskVO> send(
            @PathVariable Long id,
            @Valid @RequestBody RecheckSendDTO dto) {
        return recheckService.sendToLab(id, dto);
    }

    /** 录入复检结果并执行闭环 (合格/退货退场) */
    @PutMapping("/{id}/complete")
    public Result<RecheckTaskVO> complete(
            @PathVariable Long id,
            @Valid @RequestBody RecheckCompleteDTO dto,
            @AuthenticationPrincipal CmisUserDetails user) {
        Long userId = user != null ? user.getUserId() : 1L;
        String userName = user != null ? user.getUsername() : "admin";
        return recheckService.completeRecheck(id, dto, userId, userName);
    }
}