package com.cmis.basicdata.material.repository;

import com.cmis.basicdata.material.entity.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface MaterialRepository
        extends JpaRepository<Material, Long>, JpaSpecificationExecutor<Material> {

    Optional<Material> findByCodeAndDeletedFalse(String code);
}