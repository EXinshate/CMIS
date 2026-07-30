package com.cmis.report.service;

import com.cmis.common.api.PageResult;
import com.cmis.common.api.Result;
import com.cmis.report.dto.ReportRegisterDTO;
import com.cmis.report.dto.ReportVO;
import com.cmis.report.enums.ReportConclusion;

/**
 * 检测报告服务层接口
 */
public interface ReportService {

    /** 登记/录入检测报告 */
    Result<ReportVO> register(ReportRegisterDTO dto);

    /** 根据 ID 查询报告详情 */
    Result<ReportVO> getById(Long id);

    /** 根据取样任务 ID 查询对应报告 */
    Result<ReportVO> getBySamplingTaskId(Long samplingTaskId);

    /** 分页条件查询检测报告列表 */
    Result<PageResult<ReportVO>> page(int page, int size, Long projectId, Long labId, ReportConclusion conclusion, String keyword);
}