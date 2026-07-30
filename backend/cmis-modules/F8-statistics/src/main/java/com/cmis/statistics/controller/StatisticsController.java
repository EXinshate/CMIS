package com.cmis.statistics.controller;

import com.cmis.common.api.Result;
import com.cmis.statistics.dto.DashboardOverviewVO;
import com.cmis.statistics.dto.MaterialPassRateVO;
import com.cmis.statistics.dto.MonthlyTrendVO;
import com.cmis.statistics.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    /** 获取数据驾驶舱全局指标 */
    @GetMapping("/overview")
    public Result<DashboardOverviewVO> getOverview(@RequestParam(required = false) Long projectId) {
        return statisticsService.getOverview(projectId);
    }

    /** 获取材料质量合格率分布列表 */
    @GetMapping("/material-pass-rate")
    public Result<List<MaterialPassRateVO>> getMaterialPassRate(@RequestParam(required = false) Long projectId) {
        return statisticsService.getMaterialPassRateList(projectId);
    }

    /** 获取月度检测趋势分析 */
    @GetMapping("/monthly-trend")
    public Result<List<MonthlyTrendVO>> getMonthlyTrend(@RequestParam(required = false) Long projectId) {
        return statisticsService.getMonthlyTrend(projectId);
    }
}