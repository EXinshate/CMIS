package com.cmis.system.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@Entity
@Table(name = "sys_user_role")
@IdClass(UserRole.PK.class)
public class UserRole {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @Id
    @Column(name = "role_id")
    private Long roleId;

    @Getter
    @Setter
    public static class PK implements Serializable {
        private Long userId;
        private Long roleId;
    }
}