package com.cmis.system.controller;

import com.cmis.common.api.PageResult;
import com.cmis.common.api.Result;
import com.cmis.system.dto.SysUserDTO;
import com.cmis.system.dto.SysUserVO;
import com.cmis.system.service.SysUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/system/users")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService userService;

    @GetMapping
    public Result<PageResult<SysUserVO>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        return userService.page(page, size, keyword);
    }

    @GetMapping("/{id}")
    public Result<SysUserVO> get(@PathVariable Long id) {
        return userService.getById(id);
    }

    @PostMapping
    public Result<SysUserVO> create(@Valid @RequestBody SysUserDTO dto) {
        return userService.create(dto);
    }

    @PutMapping("/{id}")
    public Result<SysUserVO> update(@PathVariable Long id, @Valid @RequestBody SysUserDTO dto) {
        return userService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        return userService.delete(id);
    }
}