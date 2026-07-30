package com.cmis.basicdata.project.service;

import com.cmis.basicdata.common.BaseCrudService;
import com.cmis.basicdata.project.entity.Project;
import com.cmis.basicdata.project.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProjectService extends BaseCrudService<Project, ProjectRepository> {

    private final ProjectRepository repository;

    @Override
    protected ProjectRepository repo() { return repository; }
}