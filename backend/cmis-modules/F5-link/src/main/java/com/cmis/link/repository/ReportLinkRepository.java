package com.cmis.link.repository;

import com.cmis.link.entity.ReportLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 报告关联数据库操作层
 */
@Repository
public interface ReportLinkRepository extends JpaRepository<ReportLink, Long>, JpaSpecificationExecutor<ReportLink> {

    /** 检查相同报告和进场单是否已存在相同绑定 */
    boolean existsByReportIdAndAcceptanceOrderId(Long reportId, Long acceptanceOrderId);

    /** 检查相同报告和取样任务是否已存在相同绑定 */
    boolean existsByReportIdAndSamplingTaskId(Long reportId, Long samplingTaskId);

    /** 查询某份报告绑定的所有关联记录 */
    List<ReportLink> findByReportId(Long reportId);

    /** 查询某张进场单关联的所有报告记录 */
    List<ReportLink> findByAcceptanceOrderId(Long acceptanceOrderId);

    /** 查询某个取样任务关联的所有报告记录 */
    List<ReportLink> findBySamplingTaskId(Long samplingTaskId);
}