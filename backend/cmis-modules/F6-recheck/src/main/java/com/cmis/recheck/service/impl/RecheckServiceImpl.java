package com.cmis.recheck.service.impl;

import com.cmis.basicdata.lab.entity.Lab;
import com.cmis.basicdata.lab.repository.LabRepository;

import com.cmis.common.api.PageResult;
import com.cmis.common.api.Result;
import com.cmis.common.exception.BusinessException;

import com.cmis.recheck.dto.*;
import com.cmis.recheck.entity.RecheckTask;
import com.cmis.recheck.enums.RecheckStatus;
import com.cmis.recheck.repository.RecheckTaskRepository;
import com.cmis.recheck.service.RecheckService;

import com.cmis.report.entity.InspectionReport;
import com.cmis.report.enums.ReportConclusion;
import com.cmis.report.repository.InspectionReportRepository;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class RecheckServiceImpl implements RecheckService {

    private final RecheckTaskRepository recheckRepo;
    private final InspectionReportRepository reportRepo;
    private final LabRepository labRepo;

    @Override
    @Transactional
    public Result<RecheckTaskVO> createRecheck(RecheckTaskCreateDTO dto, Long userId, String userName) {
        InspectionReport report = reportRepo.findById(dto.getOriginalReportId())
                .orElseThrow(() -> new BusinessException("首检报告不存在"));

        if (report.getConclusion() != ReportConclusion.UNQUALIFIED) {
            throw new BusinessException("只有首检结论为[不合格(UNQUALIFIED)]的报告才能发起复检");
        }

        if (recheckRepo.existsByOriginalReportId(report.getId())) {
            throw new BusinessException("该不合格报告已发起过复检工单，请勿重复发起");
        }

        RecheckTask task = RecheckTask.builder()
                .recheckNo(generateRecheckNo())
                .originalReportId(report.getId())
                .originalReportNo(report.getReportNo())
                .samplingTaskId(report.getSamplingTaskId())
                .acceptanceOrderId(report.getAcceptanceOrderId())
                .projectId(report.getProjectId())
                .projectName(report.getProjectName())
                .supplierId(report.getSupplierId())
                .supplierName(report.getSupplierName())
                .materialId(report.getMaterialId())
                .materialName(report.getMaterialName())
                .specification(report.getSpecification())
                .batchNo(report.getBatchNo())
                .doubleSampleQuantity(dto.getDoubleSampleQuantity())
                .handlerId(userId)
                .handlerName(userName)
                .status(RecheckStatus.PENDING_RECHECK)
                .remark(dto.getRemark())
                .build();

        RecheckTask saved = recheckRepo.save(task);
        return Result.success(toVO(saved));
    }

    @Override
    public Result<RecheckTaskVO> getById(Long id) {
        RecheckTask task = recheckRepo.findById(id)
                .orElseThrow(() -> new BusinessException("复检工单不存在"));
        return Result.success(toVO(task));
    }

    @Override
    public Result<RecheckTaskVO> getByOriginalReportId(Long originalReportId) {
        RecheckTask task = recheckRepo.findByOriginalReportId(originalReportId)
                .orElseThrow(() -> new BusinessException("该报告尚未发起过复检"));
        return Result.success(toVO(task));
    }

    @Override
    public Result<PageResult<RecheckTaskVO>> page(int page, int size, Long projectId, RecheckStatus status, String keyword) {
        Specification<RecheckTask> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (projectId != null) {
                predicates.add(cb.equal(root.get("projectId"), projectId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (StringUtils.hasText(keyword)) {
                String pattern = "%" + keyword.trim() + "%";
                Predicate p1 = cb.like(root.get("recheckNo"), pattern);
                Predicate p2 = cb.like(root.get("originalReportNo"), pattern);
                Predicate p3 = cb.like(root.get("materialName"), pattern);
                predicates.add(cb.or(p1, p2, p3));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        PageRequest pageRequest = PageRequest.of(Math.max(0, page - 1), size, Sort.by(Sort.Direction.DESC, "id"));
        Page<RecheckTask> result = recheckRepo.findAll(spec, pageRequest);

        List<RecheckTaskVO> voList = result.getContent().stream().map(this::toVO).toList();
        return Result.success(new PageResult<>(result.getTotalElements(), page, size, voList));
    }

    @Override
    @Transactional
    public Result<RecheckTaskVO> sealDoubleSample(Long id, RecheckSealDTO dto) {
        RecheckTask task = recheckRepo.findById(id)
                .orElseThrow(() -> new BusinessException("复检工单不存在"));

        if (task.getStatus() != RecheckStatus.PENDING_RECHECK) {
            throw new BusinessException("只有[待发起复检]状态的工单才能登记加倍取样");
        }

        task.setSealNo(dto.getSealNo());
        task.setWitnessName(dto.getWitnessName());
        task.setWitnessUnit(dto.getWitnessUnit());
        if (dto.getSamplingDate() != null) {
            task.setSamplingDate(dto.getSamplingDate());
        }
        if (StringUtils.hasText(dto.getRemark())) {
            task.setRemark(dto.getRemark());
        }
        task.setStatus(RecheckStatus.DOUBLE_SAMPLED);

        RecheckTask updated = recheckRepo.save(task);
        return Result.success(toVO(updated));
    }

    @Override
    @Transactional
    public Result<RecheckTaskVO> sendToLab(Long id, RecheckSendDTO dto) {
        RecheckTask task = recheckRepo.findById(id)
                .orElseThrow(() -> new BusinessException("复检工单不存在"));

        if (task.getStatus() != RecheckStatus.DOUBLE_SAMPLED) {
            throw new BusinessException("必须完成双倍取样/封样(DOUBLE_SAMPLED)后才能发送送检");
        }

        Lab lab = labRepo.findById(dto.getRecheckLabId())
                .orElseThrow(() -> new BusinessException("指定的复检实验室不存在"));

        task.setRecheckLabId(lab.getId());
        task.setRecheckLabName(lab.getName());
        if (StringUtils.hasText(dto.getRemark())) {
            task.setRemark(dto.getRemark());
        }
        task.setStatus(RecheckStatus.SENT_RECHECK);

        RecheckTask updated = recheckRepo.save(task);
        return Result.success(toVO(updated));
    }

    @Override
    @Transactional
    public Result<RecheckTaskVO> completeRecheck(Long id, RecheckCompleteDTO dto, Long userId, String userName) {
        RecheckTask task = recheckRepo.findById(id)
                .orElseThrow(() -> new BusinessException("复检工单不存在"));

        if (task.getStatus() != RecheckStatus.SENT_RECHECK) {
            throw new BusinessException("只有[已送复检]状态的工单才能录入最终结果并闭环");
        }

        task.setRecheckReportNo(dto.getRecheckReportNo());
        task.setRecheckResult(dto.getRecheckResult());
        task.setDisposalOpinion(dto.getDisposalOpinion());
        task.setHandlerId(userId);
        task.setHandlerName(userName);

        if (Boolean.TRUE.equals(dto.getPass())) {
            task.setStatus(RecheckStatus.CLOSED_PASSED);
        } else {
            task.setStatus(RecheckStatus.CLOSED_REJECTED);
        }

        RecheckTask updated = recheckRepo.save(task);
        return Result.success(toVO(updated));
    }

    private String generateRecheckNo() {
        String prefix = "RCK-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomStr = String.format("%04d", new Random().nextInt(10000));
        return prefix + "-" + randomStr;
    }

    private RecheckTaskVO toVO(RecheckTask task) {
        RecheckTaskVO vo = new RecheckTaskVO();
        vo.setId(task.getId());
        vo.setRecheckNo(task.getRecheckNo());
        vo.setOriginalReportId(task.getOriginalReportId());
        vo.setOriginalReportNo(task.getOriginalReportNo());
        vo.setSamplingTaskId(task.getSamplingTaskId());
        vo.setAcceptanceOrderId(task.getAcceptanceOrderId());
        vo.setProjectId(task.getProjectId());
        vo.setProjectName(task.getProjectName());
        vo.setSupplierId(task.getSupplierId());
        vo.setSupplierName(task.getSupplierName());
        vo.setMaterialId(task.getMaterialId());
        vo.setMaterialName(task.getMaterialName());
        vo.setSpecification(task.getSpecification());
        vo.setBatchNo(task.getBatchNo());
        vo.setRepresentativeQuantity(task.getRepresentativeQuantity());
        vo.setDoubleSampleQuantity(task.getDoubleSampleQuantity());
        vo.setSealNo(task.getSealNo());
        vo.setWitnessName(task.getWitnessName());
        vo.setWitnessUnit(task.getWitnessUnit());
        vo.setSamplingDate(task.getSamplingDate());
        vo.setRecheckLabId(task.getRecheckLabId());
        vo.setRecheckLabName(task.getRecheckLabName());
        vo.setRecheckReportNo(task.getRecheckReportNo());
        vo.setRecheckResult(task.getRecheckResult());
        vo.setDisposalOpinion(task.getDisposalOpinion());
        vo.setHandlerId(task.getHandlerId());
        vo.setHandlerName(task.getHandlerName());
        vo.setStatus(task.getStatus());
        vo.setStatusDesc(task.getStatus() != null ? task.getStatus().getDescription() : "");
        vo.setRemark(task.getRemark());
        vo.setCreateTime(task.getCreateTime());
        return vo;
    }
}