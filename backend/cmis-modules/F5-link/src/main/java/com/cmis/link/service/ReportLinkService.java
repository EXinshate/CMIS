package com.cmis.link.service;

import com.cmis.common.api.PageResult;
import com.cmis.common.api.Result;
import com.cmis.link.dto.ReportLinkCreateDTO;
import com.cmis.link.dto.ReportLinkVO;
import com.cmis.link.enums.LinkType;

import java.util.List;

/**
 * 报告关联服务层接口
 */
public interface ReportLinkService {

    /** 建立报告关联绑定 */
    Result<ReportLinkVO> createLink(ReportLinkCreateDTO dto, Long userId, String userName);

    /** 解除/删除关联绑定 */
    Result<Void> removeLink(Long id);

    /** 根据报告 ID 获取所有绑定的关联记录 */
    Result<List<ReportLinkVO>> listByReportId(Long reportId);

    /** 根据进场单 ID 获取关联的所有报告记录 */
    Result<List<ReportLinkVO>> listByAcceptanceOrderId(Long acceptanceOrderId);

    /** 根据取样任务 ID 获取关联的所有报告记录 */
    Result<List<ReportLinkVO>> listBySamplingTaskId(Long samplingTaskId);

    /** 多条件分页查询关联记录 */
    Result<PageResult<ReportLinkVO>> page(int page, int size, Long projectId, LinkType linkType, String keyword);
}