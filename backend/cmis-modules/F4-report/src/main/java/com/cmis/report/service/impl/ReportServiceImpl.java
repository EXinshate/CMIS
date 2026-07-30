package com.cmis.report.service.impl;

import com.cmis.common.api.PageResult;
import com.cmis.common.api.Result;
import com.cmis.common.exception.BusinessException;

import com.cmis.report.dto.ReportRegisterDTO;
import com.cmis.report.dto.ReportVO;
import com.cmis.report.entity.InspectionReport;
import com.cmis.report.enums.ReportConclusion;
import com.cmis.report.repository.InspectionReportRepository;
import com.cmis.report.service.ReportService;

import com.cmis.sampling.entity.SamplingTask;
import com.cmis.sampling.repository.SamplingTaskRepository;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final InspectionReportRepository reportRepo;
    private final SamplingTaskRepository samplingTaskRepo;

    @Override
    @Transactional
    public Result<ReportVO> register(ReportRegisterDTO dto) {
        SamplingTask task = samplingTaskRepo.findById(dto.getSamplingTaskId())
                .orElseThrow(() -> new BusinessException("关联的取样任务不存在"));

        if (reportRepo.existsBySamplingTaskId(task.getId())) {
            throw new BusinessException("该取样任务已录入过检测报告，请勿重复提交");
        }

        if (reportRepo.existsByReportNo(dto.getReportNo())) {
            throw new BusinessException("报告编号已存在，请重新输入");
        }

        InspectionReport report = InspectionReport.builder()
                .reportNo(dto.getReportNo())
                .samplingTaskId(task.getId())
                .samplingTaskNo(task.getTaskNo())
                .acceptanceOrderId(task.getAcceptanceOrderId())
                .acceptanceOrderNo(task.getAcceptanceOrderNo())
                .projectId(task.getProjectId())
                .projectName(task.getProjectName())
                .supplierId(task.getSupplierId())
                .supplierName(task.getSupplierName())
                .materialId(task.getMaterialId())
                .materialName(task.getMaterialName())
                .specification(task.getSpecification())
                .batchNo(task.getBatchNo())
                .labId(task.getLabId())
                .labName(task.getLabName())
                .conclusion(dto.getConclusion())
                .reportDate(dto.getReportDate())
                .testerName(dto.getTesterName())
                .approverName(dto.getApproverName())
                .fileUrl(dto.getFileUrl())
                .ocrExtracted(false)
                .remark(dto.getRemark())
                .build();

        InspectionReport saved = reportRepo.save(report);
        return Result.success(toVO(saved));
    }

    @Override
    public Result<ReportVO> getById(Long id) {
        InspectionReport report = reportRepo.findById(id)
                .orElseThrow(() -> new BusinessException("检测报告不存在"));
        return Result.success(toVO(report));
    }

    @Override
    public Result<ReportVO> getBySamplingTaskId(Long samplingTaskId) {
        InspectionReport report = reportRepo.findBySamplingTaskId(samplingTaskId)
                .orElseThrow(() -> new BusinessException("该取样任务暂未出具检测报告"));
        return Result.success(toVO(report));
    }

    @Override
    public Result<PageResult<ReportVO>> page(int page, int size, Long projectId, Long labId, ReportConclusion conclusion, String keyword) {
        Specification<InspectionReport> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (projectId != null) {
                predicates.add(cb.equal(root.get("projectId"), projectId));
            }
            if (labId != null) {
                predicates.add(cb.equal(root.get("labId"), labId));
            }
            if (conclusion != null) {
                predicates.add(cb.equal(root.get("conclusion"), conclusion));
            }
            if (StringUtils.hasText(keyword)) {
                String pattern = "%" + keyword.trim() + "%";
                Predicate p1 = cb.like(root.get("reportNo"), pattern);
                Predicate p2 = cb.like(root.get("materialName"), pattern);
                Predicate p3 = cb.like(root.get("samplingTaskNo"), pattern);
                predicates.add(cb.or(p1, p2, p3));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        PageRequest pageRequest = PageRequest.of(Math.max(0, page - 1), size, Sort.by(Sort.Direction.DESC, "id"));
        Page<InspectionReport> result = reportRepo.findAll(spec, pageRequest);

        List<ReportVO> voList = result.getContent().stream().map(this::toVO).toList();
        return Result.success(new PageResult<>(result.getTotalElements(), page, size, voList));
    }

    private ReportVO toVO(InspectionReport report) {
        ReportVO vo = new ReportVO();
        vo.setId(report.getId());
        vo.setReportNo(report.getReportNo());
        vo.setSamplingTaskId(report.getSamplingTaskId());
        vo.setSamplingTaskNo(report.getSamplingTaskNo());
        vo.setAcceptanceOrderId(report.getAcceptanceOrderId());
        vo.setAcceptanceOrderNo(report.getAcceptanceOrderNo());
        vo.setProjectId(report.getProjectId());
        vo.setProjectName(report.getProjectName());
        vo.setSupplierId(report.getSupplierId());
        vo.setSupplierName(report.getSupplierName());
        vo.setMaterialId(report.getMaterialId());
        vo.setMaterialName(report.getMaterialName());
        vo.setSpecification(report.getSpecification());
        vo.setBatchNo(report.getBatchNo());
        vo.setLabId(report.getLabId());
        vo.setLabName(report.getLabName());
        vo.setConclusion(report.getConclusion());
        vo.setConclusionDesc(report.getConclusion() != null ? report.getConclusion().getDescription() : "");
        vo.setReportDate(report.getReportDate());
        vo.setTesterName(report.getTesterName());
        vo.setApproverName(report.getApproverName());
        vo.setFileUrl(report.getFileUrl());
        vo.setOcrExtracted(report.getOcrExtracted());
        vo.setRemark(report.getRemark());
        vo.setCreateTime(report.getCreateTime());
        return vo;
    }
}