package com.cmis.trace.service.impl;

import com.cmis.acceptance.dto.AcceptanceItemVO;
import com.cmis.acceptance.dto.AcceptanceOrderVO;
import com.cmis.acceptance.entity.AcceptanceItem;
import com.cmis.acceptance.entity.AcceptanceOrder;
import com.cmis.acceptance.enums.AcceptanceStatus;
import com.cmis.acceptance.repository.AcceptanceOrderRepository;

import com.cmis.common.api.Result;
import com.cmis.common.exception.BusinessException;

import com.cmis.link.dto.ReportLinkVO;
import com.cmis.link.entity.ReportLink;
import com.cmis.link.repository.ReportLinkRepository;

import com.cmis.recheck.dto.RecheckTaskVO;
import com.cmis.recheck.entity.RecheckTask;
import com.cmis.recheck.enums.RecheckStatus;
import com.cmis.recheck.repository.RecheckTaskRepository;

import com.cmis.report.dto.ReportVO;
import com.cmis.report.entity.InspectionReport;
import com.cmis.report.enums.ReportConclusion;
import com.cmis.report.repository.InspectionReportRepository;

import com.cmis.sampling.dto.SamplingTaskVO;
import com.cmis.sampling.entity.SamplingTask;
import com.cmis.sampling.enums.SamplingStatus;
import com.cmis.sampling.repository.SamplingTaskRepository;

import com.cmis.trace.dto.MaterialTraceVO;
import com.cmis.trace.dto.TraceNodeVO;
import com.cmis.trace.service.TraceService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TraceServiceImpl implements TraceService {

    private final AcceptanceOrderRepository acceptanceRepo;
    private final SamplingTaskRepository samplingRepo;
    private final InspectionReportRepository reportRepo;
    private final RecheckTaskRepository recheckRepo;
    private final ReportLinkRepository linkRepo;

    @Override
    @Transactional(readOnly = true)
    public Result<MaterialTraceVO> trace(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            throw new BusinessException("追溯关键字不能为空");
        }

        String kw = keyword.trim();
        MaterialTraceVO vo = new MaterialTraceVO();
        vo.setSearchKeyword(kw);

        // 1. 优先按照报告单号定位
        InspectionReport report = reportRepo.findAll().stream()
                .filter(r -> kw.equalsIgnoreCase(r.getReportNo()))
                .findFirst().orElse(null);

        // 2. 次之按照封样编号定位
        SamplingTask task = null;
        if (report != null) {
            task = samplingRepo.findById(report.getSamplingTaskId()).orElse(null);
        } else {
            task = samplingRepo.findAll().stream()
                    .filter(t -> kw.equalsIgnoreCase(r(t.getSealNo())) || kw.equalsIgnoreCase(t.getTaskNo()))
                    .findFirst().orElse(null);
            if (task != null) {
                report = reportRepo.findBySamplingTaskId(task.getId()).orElse(null);
            }
        }

        // 3. 次之按照进场单号定位
        AcceptanceOrder acceptanceOrder = null;
        if (task != null) {
            acceptanceOrder = acceptanceRepo.findById(task.getAcceptanceOrderId()).orElse(null);
        } else {
            acceptanceOrder = acceptanceRepo.findAll().stream()
                    .filter(a -> kw.equalsIgnoreCase(a.getOrderNo()))
                    .findFirst().orElse(null);
            if (acceptanceOrder != null) {
                Long orderId = acceptanceOrder.getId();
                task = samplingRepo.findAll().stream()
                        .filter(t -> orderId.equals(t.getAcceptanceOrderId()))
                        .findFirst().orElse(null);
                if (task != null) {
                    report = reportRepo.findBySamplingTaskId(task.getId()).orElse(null);
                }
            }
        }

        if (acceptanceOrder == null && task == null && report == null) {
            throw new BusinessException("未查询到与关键字[" + kw + "]相关的质检履历数据");
        }

        // 4. 查询关联的复检工单
        RecheckTask recheckTask = null;
        if (report != null) {
            recheckTask = recheckRepo.findByOriginalReportId(report.getId()).orElse(null);
        }

        // 5. 构建时间轴 Timeline
        List<TraceNodeVO> timeline = new ArrayList<>();

        if (acceptanceOrder != null) {
            timeline.add(TraceNodeVO.builder()
                    .nodeType("ACCEPTANCE")
                    .title("材料进场登记与验收")
                    .eventTime(acceptanceOrder.getCreateTime())
                    .operator(acceptanceOrder.getInspectorName())
                    .description("进场单号: " + acceptanceOrder.getOrderNo() + "，供应商: " + acceptanceOrder.getSupplierName())
                    .statusTag(acceptanceOrder.getStatus() != null ? acceptanceOrder.getStatus().getDescription() : "")
                    .build());
        }

        if (task != null) {
            timeline.add(TraceNodeVO.builder()
                    .nodeType("SAMPLING")
                    .title("见证取样与二维码封样")
                    .eventTime(task.getCreateTime())
                    .operator(task.getSamplerName())
                    .description("取样任务: " + task.getTaskNo() + "，封条号: " + r(task.getSealNo()) + "，见证人: " + r(task.getWitnessName()))
                    .statusTag(task.getStatus() != null ? task.getStatus().getDescription() : "")
                    .build());
        }

        if (report != null) {
            timeline.add(TraceNodeVO.builder()
                    .nodeType("REPORT")
                    .title("实验室出具检测报告")
                    .eventTime(report.getCreateTime())
                    .operator(report.getTesterName())
                    .description("报告编号: " + report.getReportNo() + "，检测实验室: " + report.getLabName())
                    .statusTag(report.getConclusion() != null ? report.getConclusion().getDescription() : "")
                    .build());
        }

        if (recheckTask != null) {
            timeline.add(TraceNodeVO.builder()
                    .nodeType("RECHECK")
                    .title("不合格材料加倍复检闭环")
                    .eventTime(recheckTask.getCreateTime())
                    .operator(recheckTask.getHandlerName())
                    .description("复检单号: " + recheckTask.getRecheckNo() + "，处置意见: " + r(recheckTask.getDisposalOpinion()))
                    .statusTag(recheckTask.getStatus() != null ? recheckTask.getStatus().getDescription() : "")
                    .build());
        }

        vo.setTimeline(timeline);

        // 5.1 填充各环节 VO，便于前端直接展示
        if (acceptanceOrder != null) {
            vo.setAcceptanceInfo(toAcceptanceVO(acceptanceOrder));
        }
        if (task != null) {
            vo.setSamplingInfo(toSamplingVO(task));
        }
        if (report != null) {
            vo.setReportInfo(toReportVO(report));
        }
        if (recheckTask != null) {
            vo.setRecheckInfo(toRecheckVO(recheckTask));
        }
        if (report != null) {
            List<ReportLink> links = linkRepo.findByReportId(report.getId());
            vo.setReportLinks(links.stream().map(this::toLinkVO).collect(Collectors.toList()));
        }

        // 6. 推演最终质量状态
        if (recheckTask != null) {
            if (recheckTask.getStatus() == RecheckStatus.CLOSED_PASSED) {
                vo.setFinalQualityStatus("合格 (双倍复检通过)");
            } else if (recheckTask.getStatus() == RecheckStatus.CLOSED_REJECTED) {
                vo.setFinalQualityStatus("不合格 (复检仍不合格，已退场)");
            } else {
                vo.setFinalQualityStatus("复检处理中");
            }
        } else if (report != null) {
            if (report.getConclusion() == ReportConclusion.QUALIFIED) {
                vo.setFinalQualityStatus("合格 (首检通过)");
            } else if (report.getConclusion() == ReportConclusion.UNQUALIFIED) {
                vo.setFinalQualityStatus("首检不合格 (待发起复检)");
            } else {
                vo.setFinalQualityStatus("检测中");
            }
        } else {
            vo.setFinalQualityStatus("待送检");
        }

        return Result.success(vo);
    }

    private String r(String val) {
        return StringUtils.hasText(val) ? val : "暂无";
    }

    private AcceptanceOrderVO toAcceptanceVO(AcceptanceOrder entity) {
        AcceptanceOrderVO vo = new AcceptanceOrderVO();
        vo.setId(entity.getId());
        vo.setOrderNo(entity.getOrderNo());
        vo.setProjectId(entity.getProjectId());
        vo.setProjectName(entity.getProjectName());
        vo.setSupplierId(entity.getSupplierId());
        vo.setSupplierName(entity.getSupplierName());
        vo.setAcceptanceDate(entity.getAcceptanceDate());
        vo.setInspectorId(entity.getInspectorId());
        vo.setInspectorName(entity.getInspectorName());
        vo.setStatus(entity.getStatus());
        vo.setStatusDesc(entity.getStatus() != null ? entity.getStatus().getDescription() : "");
        vo.setAuditorId(entity.getAuditorId());
        vo.setAuditorName(entity.getAuditorName());
        vo.setAuditOpinion(entity.getAuditOpinion());
        vo.setRemark(entity.getRemark());
        vo.setCreatedDate(entity.getCreateTime());
        if (entity.getItems() != null) {
            List<AcceptanceItemVO> itemVOs = entity.getItems().stream().map(this::toItemVO).collect(Collectors.toList());
            vo.setItems(itemVOs);
        }
        return vo;
    }

    private AcceptanceItemVO toItemVO(AcceptanceItem item) {
        AcceptanceItemVO vo = new AcceptanceItemVO();
        vo.setId(item.getId());
        vo.setMaterialId(item.getMaterialId());
        vo.setMaterialName(item.getMaterialName());
        vo.setSpecification(item.getSpecification());
        vo.setQuantity(item.getQuantity());
        vo.setUnit(item.getUnit());
        vo.setBatchNo(item.getBatchNo());
        vo.setCertificateNo(item.getCertificateNo());
        return vo;
    }

    private SamplingTaskVO toSamplingVO(SamplingTask t) {
        SamplingTaskVO vo = new SamplingTaskVO();
        vo.setId(t.getId());
        vo.setTaskNo(t.getTaskNo());
        vo.setAcceptanceOrderId(t.getAcceptanceOrderId());
        vo.setAcceptanceOrderNo(t.getAcceptanceOrderNo());
        vo.setProjectId(t.getProjectId());
        vo.setProjectName(t.getProjectName());
        vo.setSupplierId(t.getSupplierId());
        vo.setSupplierName(t.getSupplierName());
        vo.setMaterialId(t.getMaterialId());
        vo.setMaterialName(t.getMaterialName());
        vo.setSpecification(t.getSpecification());
        vo.setBatchNo(t.getBatchNo());
        vo.setRepresentativeQuantity(t.getRepresentativeQuantity());
        vo.setSampleQuantity(t.getSampleQuantity());
        vo.setUnit(t.getUnit());
        vo.setSealNo(t.getSealNo());
        vo.setLabId(t.getLabId());
        vo.setLabName(t.getLabName());
        vo.setSamplerId(t.getSamplerId());
        vo.setSamplerName(t.getSamplerName());
        vo.setWitnessName(t.getWitnessName());
        vo.setWitnessUnit(t.getWitnessUnit());
        vo.setSamplingDate(t.getSamplingDate());
        vo.setStatus(t.getStatus());
        vo.setStatusDesc(t.getStatus() != null ? t.getStatus().getDescription() : "");
        vo.setRemark(t.getRemark());
        vo.setCreateTime(t.getCreateTime());
        return vo;
    }

    private ReportVO toReportVO(InspectionReport r) {
        ReportVO vo = new ReportVO();
        vo.setId(r.getId());
        vo.setReportNo(r.getReportNo());
        vo.setSamplingTaskId(r.getSamplingTaskId());
        vo.setSamplingTaskNo(r.getSamplingTaskNo());
        vo.setAcceptanceOrderId(r.getAcceptanceOrderId());
        vo.setAcceptanceOrderNo(r.getAcceptanceOrderNo());
        vo.setProjectId(r.getProjectId());
        vo.setProjectName(r.getProjectName());
        vo.setSupplierId(r.getSupplierId());
        vo.setSupplierName(r.getSupplierName());
        vo.setMaterialId(r.getMaterialId());
        vo.setMaterialName(r.getMaterialName());
        vo.setSpecification(r.getSpecification());
        vo.setBatchNo(r.getBatchNo());
        vo.setLabId(r.getLabId());
        vo.setLabName(r.getLabName());
        vo.setConclusion(r.getConclusion());
        vo.setConclusionDesc(r.getConclusion() != null ? r.getConclusion().getDescription() : "");
        vo.setReportDate(r.getReportDate());
        vo.setTesterName(r.getTesterName());
        vo.setApproverName(r.getApproverName());
        vo.setFileUrl(r.getFileUrl());
        vo.setOcrExtracted(r.getOcrExtracted());
        vo.setRemark(r.getRemark());
        vo.setCreateTime(r.getCreateTime());
        return vo;
    }

    private RecheckTaskVO toRecheckVO(RecheckTask t) {
        RecheckTaskVO vo = new RecheckTaskVO();
        vo.setId(t.getId());
        vo.setRecheckNo(t.getRecheckNo());
        vo.setOriginalReportId(t.getOriginalReportId());
        vo.setOriginalReportNo(t.getOriginalReportNo());
        vo.setSamplingTaskId(t.getSamplingTaskId());
        vo.setAcceptanceOrderId(t.getAcceptanceOrderId());
        vo.setProjectId(t.getProjectId());
        vo.setProjectName(t.getProjectName());
        vo.setSupplierId(t.getSupplierId());
        vo.setSupplierName(t.getSupplierName());
        vo.setMaterialId(t.getMaterialId());
        vo.setMaterialName(t.getMaterialName());
        vo.setSpecification(t.getSpecification());
        vo.setBatchNo(t.getBatchNo());
        vo.setRepresentativeQuantity(t.getRepresentativeQuantity());
        vo.setDoubleSampleQuantity(t.getDoubleSampleQuantity());
        vo.setSealNo(t.getSealNo());
        vo.setWitnessName(t.getWitnessName());
        vo.setWitnessUnit(t.getWitnessUnit());
        vo.setSamplingDate(t.getSamplingDate());
        vo.setRecheckLabId(t.getRecheckLabId());
        vo.setRecheckLabName(t.getRecheckLabName());
        vo.setRecheckReportNo(t.getRecheckReportNo());
        vo.setRecheckResult(t.getRecheckResult());
        vo.setDisposalOpinion(t.getDisposalOpinion());
        vo.setHandlerId(t.getHandlerId());
        vo.setHandlerName(t.getHandlerName());
        vo.setStatus(t.getStatus());
        vo.setStatusDesc(t.getStatus() != null ? t.getStatus().getDescription() : "");
        vo.setRemark(t.getRemark());
        vo.setCreateTime(t.getCreateTime());
        return vo;
    }

    private ReportLinkVO toLinkVO(ReportLink l) {
        ReportLinkVO vo = new ReportLinkVO();
        vo.setId(l.getId());
        vo.setReportId(l.getReportId());
        vo.setReportNo(l.getReportNo());
        vo.setAcceptanceOrderId(l.getAcceptanceOrderId());
        vo.setAcceptanceOrderNo(l.getAcceptanceOrderNo());
        vo.setSamplingTaskId(l.getSamplingTaskId());
        vo.setSamplingTaskNo(l.getSamplingTaskNo());
        vo.setProjectId(l.getProjectId());
        vo.setProjectName(l.getProjectName());
        vo.setMaterialId(l.getMaterialId());
        vo.setMaterialName(l.getMaterialName());
        vo.setLinkType(l.getLinkType());
        vo.setLinkTypeDesc(l.getLinkType() != null ? l.getLinkType().getDescription() : "");
        vo.setOperatorId(l.getOperatorId());
        vo.setOperatorName(l.getOperatorName());
        vo.setRemark(l.getRemark());
        vo.setCreateTime(l.getCreateTime());
        return vo;
    }
}