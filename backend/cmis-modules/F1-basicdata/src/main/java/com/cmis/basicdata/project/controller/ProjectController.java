package com.cmis.basicdata.project.controller;

import com.cmis.basicdata.project.entity.Project;
import com.cmis.basicdata.project.service.ProjectService;
import com.cmis.common.api.PageQuery;
import com.cmis.common.api.PageResult;
import com.cmis.common.api.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/basicdata/project")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService service;

    @GetMapping("/{id}")
    public Result<Project> get(@PathVariable Long id) { return service.get(id); }

    @GetMapping
    public Result<List<Project>> list() { return service.list(); }

    @GetMapping("/page")
    public Result<PageResult<Project>> page(PageQuery q) { return service.page(q); }

    @PostMapping
    public Result<Project> create(@RequestBody Project e) { return service.create(e); }

    @PutMapping("/{id}")
    public Result<Project> update(@PathVariable Long id, @RequestBody Project e) {
        return service.update(id, e);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) { return service.delete(id); }
}