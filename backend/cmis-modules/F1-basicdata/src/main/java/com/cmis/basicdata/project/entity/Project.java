package com.cmis.basicdata.project.entity;

import com.cmis.common.base.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * 工程项目
 */
@Getter
@Setter
@Entity
@Table(name = "bd_project")
public class Project extends BaseEntity {

    /** 项目编号，唯一 */
    @Column(nullable = false, unique = true, length = 64)
    private String code;

    /** 项目名称 */
    @Column(nullable = false, length = 128)
    private String name;

    /** 建设单位 */
    @Column(length = 128)
    private String owner;

    /** 施工单位 */
    @Column(length = 128)
    private String builder;

    /** 监理单位 */
    @Column(length = 128)
    private String supervisor;

    /** 项目地址 */
    @Column(length = 255)
    private String address;

    /** 开工日期 */
    private LocalDate startDate;

    /** 状态：在建 / 完工 / 停工 */
    @Column(length = 16)
    private String status;

    /** 设计单位 */
    @Column(length = 128)
    private String designer;

    /** 工程类型：住宅/商业/市政/工业/公建 */
    @Column(length = 32)
    private String projType;

    /** 项目规模 */
    @Column(length = 128)
    private String scale;

    /** 计划竣工 */
    private LocalDate endDate;

    /** 备注 */
    @Column(length = 500)
    private String remark;
}