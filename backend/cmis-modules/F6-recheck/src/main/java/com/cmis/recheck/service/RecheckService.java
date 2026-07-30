package com.cmis.recheck.service;

import com.cmis.common.api.PageResult;
import com.cmis.common.api.Result;
import com.cmis.recheck.dto.*;
import com.cmis.recheck.enums.RecheckStatus;

/**
 * 复检服务层接口
 */
public interface RecheckService {

    /** 发起复检工单 */
    Result<RecheckTaskVO> createRecheck(RecheckTaskCreateDTO dto, Long userId, String userName);

    /** 根据 ID 获取复检工单详情 */
    Result<RecheckTaskVO> getById(Long id);

    /** 根据首检报告 ID 查询复检工单 */
    Result<RecheckTaskVO> getByOriginalReportId(Long originalReportId);

    /** 分页查询复检工单 */
    Result<PageResult<RecheckTaskVO>> page(int page, int size, Long projectId, RecheckStatus status, String keyword);

    /** 完成双倍取样与封样登记 */
    Result<RecheckTaskVO> sealDoubleSample(Long id, RecheckSealDTO dto);

    /** 发送送复检 */
    Result<RecheckTaskVO> sendToLab(Long id, RecheckSendDTO dto);

    /** 录入复检结果并执行关环 (判定合格/退场) */
    Result<RecheckTaskVO> completeRecheck(Long id, RecheckCompleteDTO dto, Long userId, String userName);
}