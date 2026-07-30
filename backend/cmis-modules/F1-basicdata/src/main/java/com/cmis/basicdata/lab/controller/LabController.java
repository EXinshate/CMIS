package com.cmis.basicdata.lab.controller;

import com.cmis.basicdata.lab.entity.Lab;
import com.cmis.basicdata.lab.service.LabService;
import com.cmis.common.api.PageQuery;
import com.cmis.common.api.PageResult;
import com.cmis.common.api.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/basicdata/lab")
@RequiredArgsConstructor
public class LabController {

    private final LabService service;

    @GetMapping("/{id}")
    public Result<Lab> get(@PathVariable Long id) { return service.get(id); }

    @GetMapping
    public Result<List<Lab>> list() { return service.list(); }

    @GetMapping("/page")
    public Result<PageResult<Lab>> page(PageQuery q) { return service.page(q); }

    @PostMapping
    public Result<Lab> create(@RequestBody Lab e) { return service.create(e); }

    @PutMapping("/{id}")
    public Result<Lab> update(@PathVariable Long id, @RequestBody Lab e) {
        return service.update(id, e);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) { return service.delete(id); }
}