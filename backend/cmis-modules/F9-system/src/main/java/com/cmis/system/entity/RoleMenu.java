package com.cmis.system.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@Entity
@Table(name = "sys_role_menu")
@IdClass(RoleMenu.PK.class)
public class RoleMenu {

    @Id
    @Column(name = "role_id")
    private Long roleId;

    @Id
    @Column(name = "menu_id")
    private Long menuId;

    @Getter
    @Setter
    public static class PK implements Serializable {
        private Long roleId;
        private Long menuId;
    }
}