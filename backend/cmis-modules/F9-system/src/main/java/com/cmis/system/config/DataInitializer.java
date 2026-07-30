package com.cmis.system.config;

import com.cmis.system.entity.*;
import com.cmis.system.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final SysUserRepository userRepo;
    private final SysRoleRepository roleRepo;
    private final SysMenuRepository menuRepo;
    private final SysDictRepository dictRepo;
    private final PasswordEncoder passwordEncoder;

    @Bean
    @Transactional
    public ApplicationRunner initSystemData() {
        return args -> {
            initRoles();
            initMenus();
            initDicts();
            initAdmin();
            log.info("[DataInitializer] 系统数据预置完成");
        };
    }

    private void initRoles() {
        if (roleRepo.count() > 0) return;
        SysRole admin = new SysRole();
        admin.setCode("ADMIN"); admin.setName("系统管理员");
        admin.setDescription("超级管理员"); admin.setEnabled(true);
        roleRepo.save(admin);

        SysRole user = new SysRole();
        user.setCode("USER"); user.setName("普通用户");
        user.setDescription("基础角色"); user.setEnabled(true);
        roleRepo.save(user);
        log.info("预置角色: ADMIN, USER");
    }

    private void initMenus() {
        if (menuRepo.count() > 0) return;
        save("dashboard", "首页看板", "/dashboard", "Dashboard", 0L, 1);
        save("F1", "基础数据", "/basicdata", "Folder", 0L, 10);
        save("F2", "进场验收", "/acceptance", "Folder", 0L, 20);
        save("F3", "取样送检", "/sampling", "Folder", 0L, 30);
        save("F4", "检测报告", "/report", "Folder", 0L, 40);
        save("F5", "报告关联", "/link", "Folder", 0L, 50);
        save("F6", "复检处理", "/recheck", "Folder", 0L, 60);
        save("F7", "追溯查询", "/trace", "Folder", 0L, 70);
        save("F8", "统计看板", "/statistics", "Folder", 0L, 80);
        save("F9", "系统管理", "/system", "Setting", 0L, 90);
        save("F10", "移动端", "/mobile", "Mobile", 0L, 100);
        log.info("预置菜单: 10 个顶层模块");
    }

    private SysMenu save(String code, String name, String path, String icon, Long parentId, int order) {
        SysMenu m = new SysMenu();
        m.setCode(code); m.setName(name); m.setPath(path); m.setIcon(icon);
        m.setParentId(parentId); m.setOrderNum(order);
        m.setType("MENU"); m.setEnabled(true);
        return menuRepo.save(m);
    }

    private void initDicts() {
        if (dictRepo.count() > 0) return;
        saveDict("acceptance_status", "PENDING", "待审核", 1);
        saveDict("acceptance_status", "APPROVED", "通过", 2);
        saveDict("acceptance_status", "REJECTED", "不通过", 3);
        saveDict("report_result", "PASS", "合格", 1);
        saveDict("report_result", "FAIL", "不合格", 2);
        saveDict("report_result", "CONDITIONAL", "让步接收", 3);
        saveDict("material_category", "STEEL", "钢筋", 1);
        saveDict("material_category", "CEMENT", "水泥", 2);
        saveDict("material_category", "CONCRETE", "混凝土", 3);
        saveDict("material_category", "BRICK", "砌块", 4);
        log.info("预置字典: 3 个字典类型");
    }

    private void saveDict(String type, String code, String label, int order) {
        SysDict d = new SysDict();
        d.setType(type); d.setCode(code); d.setLabel(label);
        d.setOrderNum(order); d.setEnabled(true);
        dictRepo.save(d);
    }

    private void initAdmin() {
        if (userRepo.count() > 0) return;
        SysRole adminRole = roleRepo.findByCodeAndDeletedFalse("ADMIN")
                .orElseThrow(() -> new IllegalStateException("ADMIN 角色未初始化"));
        SysUser admin = new SysUser();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRealName("系统管理员");
        admin.setEnabled(true);
        admin.getRoles().add(adminRole);
        userRepo.save(admin);
        log.info("预置管理员: admin / admin123");
    }
}