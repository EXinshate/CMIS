package com.cmis.acceptance.entity;

import com.cmis.acceptance.enums.AcceptanceStatus;
import com.cmis.common.base.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
@Entity
@Table(name = "act_acceptance_order")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AcceptanceOrder extends BaseEntity {

    /** 验收单编号（如：ACT-20260725-001） */
    @Column(nullable = false, unique = true, length = 64)
    private String orderNo;

    /** 关联项目 ID (bd_project) */
    @Column(nullable = false)
    private Long projectId;

    /** 项目名称快照 */
    private String projectName;

    /** 关联供应商 ID (bd_supplier) */
    @Column(nullable = false)
    private Long supplierId;

    /** 供应商名称快照 */
    private String supplierName;

    /** 进场/验收日期 */
    @Column(nullable = false)
    private LocalDate acceptanceDate;

    /** 登记人/验收人 ID */
    private Long inspectorId;

    /** 登记人/验收人 姓名 */
    private String inspectorName;

    /** 审核状态 */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private AcceptanceStatus status;

    /** 审核人 ID */
    private Long auditorId;

    /** 审核人姓名 */
    private String auditorName;

    /** 审核意见 */
    @Column(length = 500)
    private String auditOpinion;

    /** 备注 */
    @Column(length = 500)
    private String remark;

    /** 关联的明细表 (级联保存与删除) */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @ToString.Exclude
    @Builder.Default
    private List<AcceptanceItem> items = new ArrayList<>();

    public void addItem(AcceptanceItem item) {
        items.add(item);
        item.setOrder(this);
    }
}