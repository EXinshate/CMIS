package com.cmis.trace.dto;

import com.cmis.acceptance.dto.AcceptanceOrderVO;
import com.cmis.link.dto.ReportLinkVO;
import com.cmis.recheck.dto.RecheckTaskVO;
import com.cmis.report.dto.ReportVO;
import com.cmis.sampling.dto.SamplingTaskVO;
import lombok.Data;

import java.util.List;

/**
 * 材料全生命周期一码追溯聚合对象 VO
 */
@Data
public class MaterialTraceVO {

    /** 追溯检索关键字 */
    private String searchKeyword;

    /** F2 进场验收单信息 */
    private AcceptanceOrderVO acceptanceInfo;

    /** F3 取样送检任务信息 */
    private SamplingTaskVO samplingInfo;

    /** F4 首检检测报告信息 */
    private ReportVO reportInfo;

    /** F6 加倍复检信息 (若首检不合格) */
    private RecheckTaskVO recheckInfo;

    /** F5 多维报告关联列表 */
    private List<ReportLinkVO> reportLinks;

    /** 状态机推演出的最终质量结论：QUALIFIED(合格准用) / UNQUALIFIED(不合格退场) / IN_PROGRESS(检测流转中) */
    private String finalQualityStatus;

    /** 全生命周期链条时间轴列表 */
    private List<TraceNodeVO> timeline;
}