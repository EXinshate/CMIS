package com.cmis.system.entity;

import com.cmis.common.base.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "sys_dict")
public class SysDict extends BaseEntity {

    @Column(nullable = false, length = 64)
    private String type;

    @Column(nullable = false, length = 16)
    private String code;

    @Column(nullable = false, length = 64)
    private String label;

    @Column
    private Integer orderNum = 0;

    @Column(nullable = false)
    private Boolean enabled = true;
}