package com.cmis.statistics.service.impl;

import com.cmis.acceptance.repository.AcceptanceOrderRepository;

import com.cmis.common.api.Result;

import com.cmis.recheck.repository.RecheckTaskRepository;

import com.cmis.report.entity.InspectionReport;
import com.cmis.report.enums.ReportConclusion;
import com.cmis.report.repository.InspectionReportRepository;

import com.cmis.sampling.repository.SamplingTaskRepository;

import com.cmis.statistics.dto.DashboardOverviewVO;
import com.cmis.statistics.dto.MaterialPassRateVO;
import com.cmis.statistics.dto.MonthlyTrendVO;
import com.cmis.statistics.service.StatisticsService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final AcceptanceOrderRepository acceptanceRepo;
    private final SamplingTaskRepository samplingRepo;
    private final InspectionReportRepository reportRepo;
    private final RecheckTaskRepository recheckRepo;

    @Override
    public Result<DashboardOverviewVO> getOverview(Long projectId) {
        long totalAcceptance = acceptanceRepo.count();
        long totalSampling = samplingRepo.count();
        long totalReports = reportRepo.count();
        long totalRecheck = recheckRepo.count();

        List<InspectionReport> allReports = reportRepo.findAll();
        long qualifiedCount = allReports.stream().filter(r -> r.getConclusion() == ReportConclusion.QUALIFIED).count();
        long unqualifiedCount = allReports.stream().filter(r -> r.getConclusion() == ReportConclusion.UNQUALIFIED).count();

        BigDecimal passRate = BigDecimal.ZERO;
        if (totalReports > 0) {
            passRate = BigDecimal.valueOf(qualifiedCount)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(totalReports), 2, RoundingMode.HALF_UP);
        }

        DashboardOverviewVO vo = DashboardOverviewVO.builder()
                .totalAcceptanceOrders(totalAcceptance)
                .totalSamplingTasks(totalSampling)
                .totalReports(totalReports)
                .qualifiedReports(qualifiedCount)
                .unqualifiedReports(unqualifiedCount)
                .passRate(passRate)
                .totalRecheckTasks(totalRecheck)
                .build();

        return Result.success(vo);
    }

    @Override
    public Result<List<MaterialPassRateVO>> getMaterialPassRateList(Long projectId) {
        List<InspectionReport> allReports = reportRepo.findAll();
        Map<String, List<InspectionReport>> map = new HashMap<>();

        for (InspectionReport report : allReports) {
            String name = report.getMaterialName() != null ? report.getMaterialName() : "未知材料";
            map.computeIfAbsent(name, k -> new ArrayList<>()).add(report);
        }

        List<MaterialPassRateVO> result = new ArrayList<>();
        for (Map.Entry<String, List<InspectionReport>> entry : map.entrySet()) {
            String matName = entry.getKey();
            List<InspectionReport> list = entry.getValue();
            long total = list.size();
            long qualified = list.stream().filter(r -> r.getConclusion() == ReportConclusion.QUALIFIED).count();
            long unqualified = list.stream().filter(r -> r.getConclusion() == ReportConclusion.UNQUALIFIED).count();

            BigDecimal passRate = total > 0 ? BigDecimal.valueOf(qualified)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;

            result.add(MaterialPassRateVO.builder()
                    .materialName(matName)
                    .totalInspections(total)
                    .qualifiedCount(qualified)
                    .unqualifiedCount(unqualified)
                    .passRate(passRate)
                    .build());
        }

        result.sort((a, b) -> Long.compare(b.getTotalInspections(), a.getTotalInspections()));
        return Result.success(result);
    }

    @Override
    public Result<List<MonthlyTrendVO>> getMonthlyTrend(Long projectId) {
        List<InspectionReport> allReports = reportRepo.findAll();
        Map<String, MonthlyTrendVO> trendMap = new TreeMap<>();

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM");
        for (InspectionReport report : allReports) {
            String month = report.getReportDate() != null ? report.getReportDate().format(fmt) : "其他";
            MonthlyTrendVO vo = trendMap.computeIfAbsent(month, k -> MonthlyTrendVO.builder()
                    .month(k)
                    .acceptanceCount(0)
                    .reportCount(0)
                    .unqualifiedCount(0)
                    .build());

            vo.setReportCount(vo.getReportCount() + 1);
            if (report.getConclusion() == ReportConclusion.UNQUALIFIED) {
                vo.setUnqualifiedCount(vo.getUnqualifiedCount() + 1);
            }
        }

        return Result.success(new ArrayList<>(trendMap.values()));
    }
}