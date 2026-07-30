package com.cmis.statistics.service;

import com.cmis.common.api.Result;
import com.cmis.statistics.dto.DashboardOverviewVO;
import com.cmis.statistics.dto.MaterialPassRateVO;
import com.cmis.statistics.dto.MonthlyTrendVO;

import java.util.List;

/**
 * 统计看板服务层接口
 */
public interface StatisticsService {

    /** 获取全局概览指标数据 */
    Result<DashboardOverviewVO> getOverview(Long projectId);

    /** 获取材料质量合格率分布排行 */
    Result<List<MaterialPassRateVO>> getMaterialPassRateList(Long projectId);

    /** 获取月度检测趋势分析 */
    Result<List<MonthlyTrendVO>> getMonthlyTrend(Long projectId);
}