package com.cmis.sampling.controller;

import com.cmis.common.api.PageResult;
import com.cmis.common.api.Result;
import com.cmis.security.CmisUserDetails;
import com.cmis.sampling.dto.*;
import com.cmis.sampling.enums.SamplingStatus;
import com.cmis.sampling.service.SamplingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sampling/tasks")
@RequiredArgsConstructor
public class SamplingController {

    private final SamplingService samplingService;

    /** 由已通过的进场验收单自动生成取样送检任务 */
    @PostMapping("/auto-generate/{acceptanceOrderId}")
    public Result<List<SamplingTaskVO>> autoGenerate(@PathVariable Long acceptanceOrderId) {
        return samplingService.autoGenerateFromAcceptanceOrder(acceptanceOrderId);
    }

    /** 手动创建取样任务 */
    @PostMapping
    public Result<SamplingTaskVO> create(
            @Valid @RequestBody SamplingTaskCreateDTO dto,
            @AuthenticationPrincipal CmisUserDetails user) {
        Long userId = user != null ? user.getUserId() : 1L;
        String userName = user != null ? user.getUsername() : "admin";
        return samplingService.createTask(dto, userId, userName);
    }

    /** 获取取样任务详情 */
    @GetMapping("/{id}")
    public Result<SamplingTaskVO> get(@PathVariable Long id) {
        return samplingService.getById(id);
    }

    /** 分页查询取样任务 */
    @GetMapping
    public Result<PageResult<SamplingTaskVO>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long labId,
            @RequestParam(required = false) SamplingStatus status,
            @RequestParam(required = false) String keyword) {
        return samplingService.page(page, size, projectId, labId, status, keyword);
    }

    /** 现场取样与封样登记 */
    @PutMapping("/{id}/seal")
    public Result<SamplingTaskVO> seal(
            @PathVariable Long id,
            @Valid @RequestBody SamplingSealDTO dto,
            @AuthenticationPrincipal CmisUserDetails user) {
        Long userId = user != null ? user.getUserId() : 1L;
        String userName = user != null ? user.getUsername() : "admin";
        return samplingService.sealSample(id, dto, userId, userName);
    }

    /** 分配实验室并发送送检 */
    @PutMapping("/{id}/send")
    public Result<SamplingTaskVO> send(
            @PathVariable Long id,
            @Valid @RequestBody SamplingSendDTO dto) {
        return samplingService.sendToLab(id, dto);
    }

    /** 实验室确认接收样品 */
    @PutMapping("/{id}/receive")
    public Result<SamplingTaskVO> receive(
            @PathVariable Long id,
            @AuthenticationPrincipal CmisUserDetails user) {
        Long userId = user != null ? user.getUserId() : 1L;
        String userName = user != null ? user.getUsername() : "admin";
        return samplingService.receiveByLab(id, userId, userName);
    }
}