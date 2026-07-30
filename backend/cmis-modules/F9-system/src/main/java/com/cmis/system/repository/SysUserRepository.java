package com.cmis.system.repository;

import com.cmis.system.entity.SysUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SysUserRepository extends JpaRepository<SysUser, Long> {

    /** 按用户名查询（排除已删除） */
    @Query("SELECT u FROM SysUser u WHERE u.username = :username AND u.deleted = 0")
    Optional<SysUser> findByUsername(@Param("username") String username);

    /** 关键字模糊分页（用户名或真实姓名） */
    @Query("SELECT u FROM SysUser u WHERE u.deleted = 0 " +
           "AND (u.username LIKE %:keyword% OR u.realName LIKE %:keyword%)")
    Page<SysUser> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
}