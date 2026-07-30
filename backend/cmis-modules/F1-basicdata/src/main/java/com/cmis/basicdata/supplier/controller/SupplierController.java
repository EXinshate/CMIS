package com.cmis.basicdata.supplier.controller;

import com.cmis.basicdata.supplier.entity.Supplier;
import com.cmis.basicdata.supplier.service.SupplierService;
import com.cmis.common.api.PageQuery;
import com.cmis.common.api.PageResult;
import com.cmis.common.api.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/basicdata/supplier")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService service;

    @GetMapping("/{id}")
    public Result<Supplier> get(@PathVariable Long id) { return service.get(id); }

    @GetMapping
    public Result<List<Supplier>> list() { return service.list(); }

    @GetMapping("/page")
    public Result<PageResult<Supplier>> page(PageQuery q) { return service.page(q); }

    @PostMapping
    public Result<Supplier> create(@RequestBody Supplier e) { return service.create(e); }

    @PutMapping("/{id}")
    public Result<Supplier> update(@PathVariable Long id, @RequestBody Supplier e) {
        return service.update(id, e);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) { return service.delete(id); }
}