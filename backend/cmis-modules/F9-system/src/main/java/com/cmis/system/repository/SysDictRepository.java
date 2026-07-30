package com.cmis.system.repository;

import com.cmis.system.entity.SysDict;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SysDictRepository extends JpaRepository<SysDict, Long> {
    List<SysDict> findByTypeAndEnabledTrueAndDeletedFalseOrderByOrderNum(String type);
}