package com.cmis.basicdata.lab.entity;

import com.cmis.common.base.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 检测机构
 */
@Getter
@Setter
@Entity
@Table(name = "bd_lab")
public class Lab extends BaseEntity {

    /** 机构编码，唯一 */
    @Column(nullable = false, unique = true, length = 64)
    private String code;

    /** 机构名称 */
    @Column(nullable = false, length = 128)
    private String name;

    /** 资质等级：甲级 / 乙级 / 丙级 */
    @Column(length = 16)
    private String level;

    /** CMA 证书编号 */
    @Column(length = 64)
    private String cmaNo;

    /** 联系人 */
    @Column(length = 32)
    private String contact;

    /** 联系电话 */
    @Column(length = 32)
    private String phone;

    /** 地址 */
    @Column(length = 255)
    private String address;

    /** 检测能力（多个以逗号分隔） */
    @Column(length = 255)
    private String abilities;

    /** CMA 有效期 */
    @Column(length = 32)
    private String cmaExpiry;

    /** 备注 */
    @Column(length = 500)
    private String remark;
}