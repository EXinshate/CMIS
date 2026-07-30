package com.cmis.basicdata.material.entity;

import com.cmis.common.base.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 物资 / 材料字典
 */
@Getter
@Setter
@Entity
@Table(name = "bd_material")
public class Material extends BaseEntity {

    /** 物资编码，唯一 */
    @Column(nullable = false, unique = true, length = 64)
    private String code;

    /** 物资名称 */
    @Column(nullable = false, length = 128)
    private String name;

    /** 规格型号 */
    @Column(length = 128)
    private String spec;

    /** 计量单位：吨 / 米 / 立方米 / 件 */
    @Column(length = 16)
    private String unit;

    /** 类别：钢筋 / 水泥 / 砂石 / 砌块 / 防水 / … */
    @Column(length = 32)
    private String category;

    /** 是否关键物资（影响是否强制送检） */
    @Column(nullable = false)
    private Boolean critical = false;

    /** 备注 */
    @Column(length = 255)
    private String remark;
}