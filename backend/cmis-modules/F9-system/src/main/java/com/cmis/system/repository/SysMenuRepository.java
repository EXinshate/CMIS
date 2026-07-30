package com.cmis.system.repository;

import com.cmis.system.entity.SysMenu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SysMenuRepository extends JpaRepository<SysMenu, Long> {
    List<SysMenu> findByEnabledTrueAndDeletedFalseOrderByOrderNum();
}