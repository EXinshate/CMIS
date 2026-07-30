package com.cmis.system.entity;

import com.cmis.common.base.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "sys_menu")
public class SysMenu extends BaseEntity {

    @Column(nullable = false, length = 64)
    private String code;

    @Column(nullable = false, length = 64)
    private String name;

    @Column(length = 255)
    private String path;

    @Column(length = 64)
    private String icon;

    @Column
    private Long parentId = 0L;

    @Column(nullable = false)
    private Integer orderNum = 0;

    /** MENU / BUTTON */
    @Column(nullable = false, length = 16)
    private String type = "MENU";

    @Column(nullable = false)
    private Boolean enabled = true;
}