package com.cmis.sampling.service;

import com.cmis.common.api.PageResult;
import com.cmis.common.api.Result;
import com.cmis.sampling.dto.*;
import com.cmis.sampling.enums.SamplingStatus;

import java.util.List;

/**
 * 取样送检服务层接口
 */
public interface SamplingService {

    /** 由 F2 进场验收单通过后，自动生成对应的取样任务列表 */
    Result<List<SamplingTaskVO>> autoGenerateFromAcceptanceOrder(Long acceptanceOrderId);

    /** 手动创建取样任务 */
    Result<SamplingTaskVO> createTask(SamplingTaskCreateDTO dto, Long userId, String userName);

    /** 根据 ID 查询取样任务详情 */
    Result<SamplingTaskVO> getById(Long id);

    /** 分页条件查询取样任务 */
    Result<PageResult<SamplingTaskVO>> page(int page, int size, Long projectId, Long labId, SamplingStatus status, String keyword);

    /** 现场取样与封样登记 */
    Result<SamplingTaskVO> sealSample(Long id, SamplingSealDTO dto, Long userId, String userName);

    /** 样品分配实验室并发送送检 */
    Result<SamplingTaskVO> sendToLab(Long id, SamplingSendDTO dto);

    /** 实验室确认接收样品 */
    Result<SamplingTaskVO> receiveByLab(Long id, Long userId, String userName);
}