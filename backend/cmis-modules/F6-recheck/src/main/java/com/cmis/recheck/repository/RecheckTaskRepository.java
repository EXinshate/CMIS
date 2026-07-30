package com.cmis.recheck.repository;

import com.cmis.recheck.entity.RecheckTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 复检任务数据库操作层
 */
@Repository
public interface RecheckTaskRepository extends JpaRepository<RecheckTask, Long>, JpaSpecificationExecutor<RecheckTask> {

    /** 检查某份首检不合格报告是否已发起过复检 */
    boolean existsByOriginalReportId(Long originalReportId);

    /** 根据首检报告 ID 获取复检工单 */
    Optional<RecheckTask> findByOriginalReportId(Long originalReportId);
}