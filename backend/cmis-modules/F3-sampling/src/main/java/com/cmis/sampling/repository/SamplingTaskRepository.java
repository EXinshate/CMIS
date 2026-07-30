package com.cmis.sampling.repository;

import com.cmis.sampling.entity.SamplingTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

/**
 * 取样任务数据库操作层
 */
@Repository
public interface SamplingTaskRepository extends JpaRepository<SamplingTask, Long>, JpaSpecificationExecutor<SamplingTask> {

    /** 检查任务单号是否存在 */
    boolean existsByTaskNo(String taskNo);

    /** 检查对应的验收单和材料是否已生成过取样任务 */
    boolean existsByAcceptanceOrderIdAndMaterialId(Long acceptanceOrderId, Long materialId);
}