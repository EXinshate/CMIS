package com.cmis.report.repository;

import com.cmis.report.entity.InspectionReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 检测报告数据库操作层
 */
@Repository
public interface InspectionReportRepository extends JpaRepository<InspectionReport, Long>, JpaSpecificationExecutor<InspectionReport> {

    /** 检查报告单号是否存在 */
    boolean existsByReportNo(String reportNo);

    /** 检查对应的取样任务是否已录入过报告 */
    boolean existsBySamplingTaskId(Long samplingTaskId);

    /** 根据取样任务 ID 获取报告 */
    Optional<InspectionReport> findBySamplingTaskId(Long samplingTaskId);
}