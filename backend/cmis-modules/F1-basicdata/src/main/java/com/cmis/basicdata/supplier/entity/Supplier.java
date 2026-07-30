package com.cmis.basicdata.supplier.entity;

import com.cmis.common.base.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 供应商档案
 */
@Getter
@Setter
@Entity
@Table(name = "bd_supplier")
public class Supplier extends BaseEntity {

    /** 供应商编码，唯一 */
    @Column(nullable = false, unique = true, length = 64)
    private String code;

    /** 供应商名称 */
    @Column(nullable = false, length = 128)
    private String name;

    /** 统一社会信用代码 */
    @Column(length = 32)
    private String creditCode;

    /** 联系人 */
    @Column(length = 32)
    private String contact;

    /** 联系电话 */
    @Column(length = 32)
    private String phone;

    /** 供应范围 / 备注 */
    @Column(length = 255)
    private String remark;

    /** 评级：A 战略 / B 长期 / C 合格 / D 观察 */
    @Column(length = 8)
    private String level;

    /** 供应范围分类 */
    @Column(length = 255)
    private String supplierScope;

    /** 公司地址 */
    @Column(length = 255)
    private String address;
}