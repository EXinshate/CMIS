package com.cmis.statistics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 按材料分类/名称统计合格率 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaterialPassRateVO {

    private String materialName;

    private long totalInspections;

    private long qualifiedCount;

    private long unqualifiedCount;

    private BigDecimal passRate;
}