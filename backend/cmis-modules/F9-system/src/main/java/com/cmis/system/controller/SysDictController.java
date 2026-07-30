package com.cmis.system.controller;

import com.cmis.common.api.Result;
import com.cmis.system.entity.SysDict;
import com.cmis.system.repository.SysDictRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system/dicts")
@RequiredArgsConstructor
public class SysDictController {

    private final SysDictRepository dictRepo;

    @GetMapping("/{type}")
    public Result<List<SysDict>> byType(@PathVariable String type) {
        return Result.success(dictRepo.findByTypeAndEnabledTrueAndDeletedFalseOrderByOrderNum(type));
    }
}