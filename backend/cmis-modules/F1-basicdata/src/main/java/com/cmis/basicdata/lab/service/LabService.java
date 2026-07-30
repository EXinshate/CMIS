package com.cmis.basicdata.lab.service;

import com.cmis.basicdata.common.BaseCrudService;
import com.cmis.basicdata.lab.entity.Lab;
import com.cmis.basicdata.lab.repository.LabRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LabService extends BaseCrudService<Lab, LabRepository> {

    private final LabRepository repository;

    @Override
    protected LabRepository repo() { return repository; }
}