package com.cmis.basicdata.material.service;

import com.cmis.basicdata.common.BaseCrudService;
import com.cmis.basicdata.material.entity.Material;
import com.cmis.basicdata.material.repository.MaterialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MaterialService extends BaseCrudService<Material, MaterialRepository> {

    private final MaterialRepository repository;

    @Override
    protected MaterialRepository repo() { return repository; }
}