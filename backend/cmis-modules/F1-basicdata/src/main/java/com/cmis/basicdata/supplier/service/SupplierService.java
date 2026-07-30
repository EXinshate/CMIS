package com.cmis.basicdata.supplier.service;

import com.cmis.basicdata.common.BaseCrudService;
import com.cmis.basicdata.supplier.entity.Supplier;
import com.cmis.basicdata.supplier.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SupplierService extends BaseCrudService<Supplier, SupplierRepository> {

    private final SupplierRepository repository;

    @Override
    protected SupplierRepository repo() { return repository; }
}
