package com.cmis.acceptance.entity;

import com.cmis.common.base.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@Data
@Entity
@Table(name = "act_acceptance_item")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AcceptanceItem extends BaseEntity {

    /** 所属验收主表 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    @ToString.Exclude
    @JsonIgnore
    private AcceptanceOrder order;

    /** 关联材料 ID (bd_material) */
    @Column(nullable = false)
    private Long materialId;

    /** 材料名称快照 */
    private String materialName;

    /** 规格型号 */
    private String specification;

    /** 进场数量 */
    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal quantity;

    /** 计量单位 */
    @Column(length = 32)
    private String unit;

    /** 出厂批号/生产批号 */
    @Column(length = 128)
    private String batchNo;

    /** 质保书/合格证编号 */
    @Column(length = 128)
    private String certificateNo;
}