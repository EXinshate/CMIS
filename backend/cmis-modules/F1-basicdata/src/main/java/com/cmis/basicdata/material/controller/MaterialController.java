package com.cmis.basicdata.material.controller;

import com.cmis.basicdata.material.entity.Material;
import com.cmis.basicdata.material.service.MaterialService;
import com.cmis.common.api.PageQuery;
import com.cmis.common.api.PageResult;
import com.cmis.common.api.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/basicdata/material")
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialService service;

    @GetMapping("/{id}")
    public Result<Material> get(@PathVariable Long id) { return service.get(id); }

    @GetMapping
    public Result<List<Material>> list() { return service.list(); }

    @GetMapping("/page")
    public Result<PageResult<Material>> page(PageQuery q) { return service.page(q); }

    @PostMapping
    public Result<Material> create(@RequestBody Material e) { return service.create(e); }

    @PutMapping("/{id}")
    public Result<Material> update(@PathVariable Long id, @RequestBody Material e) {
        return service.update(id, e);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) { return service.delete(id); }
}