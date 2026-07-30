package com.cmis.basicdata.lab.repository;

import com.cmis.basicdata.lab.entity.Lab;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface LabRepository
        extends JpaRepository<Lab, Long>, JpaSpecificationExecutor<Lab> {

    Optional<Lab> findByCodeAndDeletedFalse(String code);
}