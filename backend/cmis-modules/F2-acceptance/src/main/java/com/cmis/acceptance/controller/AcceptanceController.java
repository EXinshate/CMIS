package com.cmis.acceptance.controller;

import com.cmis.acceptance.dto.AcceptanceOrderAuditDTO;
import com.cmis.acceptance.dto.AcceptanceOrderCreateDTO;
import com.cmis.acceptance.dto.AcceptanceOrderVO;
import com.cmis.acceptance.enums.AcceptanceStatus;
import com.cmis.acceptance.service.AcceptanceService;
import com.cmis.common.api.PageResult;
import com.cmis.common.api.Result;
import com.cmis.security.CmisUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/acceptance/orders")
@RequiredArgsConstructor
public class AcceptanceController {

    private final AcceptanceService acceptanceService;

    /** 创建进场验收单 */
    @PostMapping
    public Result<AcceptanceOrderVO> create(
            @Valid @RequestBody AcceptanceOrderCreateDTO dto,
            @AuthenticationPrincipal CmisUserDetails user) {
        Long userId = user != null ? user.getUserId() : 1L;
        String userName = user != null ? user.getUsername() : "admin";
        return acceptanceService.create(dto, userId, userName);
    }

    /** 验收单详情 */
    @GetMapping("/{id}")
    public Result<AcceptanceOrderVO> get(@PathVariable Long id) {
        return acceptanceService.getById(id);
    }

    /** 分页查询进场验收单 */
    @GetMapping
    public Result<PageResult<AcceptanceOrderVO>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) AcceptanceStatus status) {
        return acceptanceService.page(page, size, projectId, supplierId, status);
    }

    /** 审核进场验收单 (通过/退回) */
    @PutMapping("/{id}/audit")
    public Result<AcceptanceOrderVO> audit(
            @PathVariable Long id,
            @Valid @RequestBody AcceptanceOrderAuditDTO dto,
            @AuthenticationPrincipal CmisUserDetails user) {
        Long userId = user != null ? user.getUserId() : 1L;
        String userName = user != null ? user.getUsername() : "admin";
        return acceptanceService.audit(id, dto, userId, userName);
    }
}