package com.cmis.link.service.impl;

import com.cmis.acceptance.entity.AcceptanceOrder;
import com.cmis.acceptance.repository.AcceptanceOrderRepository;

import com.cmis.common.api.PageResult;
import com.cmis.common.api.Result;
import com.cmis.common.exception.BusinessException;

import com.cmis.link.dto.ReportLinkCreateDTO;
import com.cmis.link.dto.ReportLinkVO;
import com.cmis.link.entity.ReportLink;
import com.cmis.link.enums.LinkType;
import com.cmis.link.repository.ReportLinkRepository;
import com.cmis.link.service.ReportLinkService;

import com.cmis.report.entity.InspectionReport;
import com.cmis.report.repository.InspectionReportRepository;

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
public class ReportLinkServiceImpl implements ReportLinkService {

    private final ReportLinkRepository linkRepo;
    private final InspectionReportRepository reportRepo;
    private final AcceptanceOrderRepository acceptanceOrderRepo;
    private final SamplingTaskRepository samplingTaskRepo;

    @Override
    @Transactional
    public Result<ReportLinkVO> createLink(ReportLinkCreateDTO dto, Long userId, String userName) {
        InspectionReport report = reportRepo.findById(dto.getReportId())
                .orElseThrow(() -> new BusinessException("关联的检测报告不存在"));

        Long acceptanceOrderId = dto.getAcceptanceOrderId();
        String acceptanceOrderNo = null;
        if (acceptanceOrderId != null) {
            AcceptanceOrder order = acceptanceOrderRepo.findById(acceptanceOrderId)
                    .orElseThrow(() -> new BusinessException("关联的进场验收单不存在"));
            acceptanceOrderNo = order.getOrderNo();

            if (linkRepo.existsByReportIdAndAcceptanceOrderId(report.getId(), acceptanceOrderId)) {
                throw new BusinessException("该报告与此进场单已建立关联，请勿重复绑定");
            }
        }

        Long samplingTaskId = dto.getSamplingTaskId();
        String samplingTaskNo = null;
        if (samplingTaskId != null) {
            SamplingTask task = samplingTaskRepo.findById(samplingTaskId)
                    .orElseThrow(() -> new BusinessException("关联的取样任务不存在"));
            samplingTaskNo = task.getTaskNo();

            if (linkRepo.existsByReportIdAndSamplingTaskId(report.getId(), samplingTaskId)) {
                throw new BusinessException("该报告与此取样任务已建立关联，请勿重复绑定");
            }
        }

        ReportLink link = ReportLink.builder()
                .reportId(report.getId())
                .reportNo(report.getReportNo())
                .acceptanceOrderId(acceptanceOrderId)
                .acceptanceOrderNo(acceptanceOrderNo)
                .samplingTaskId(samplingTaskId)
                .samplingTaskNo(samplingTaskNo)
                .projectId(report.getProjectId())
                .projectName(report.getProjectName())
                .materialId(report.getMaterialId())
                .materialName(report.getMaterialName())
                .linkType(dto.getLinkType())
                .operatorId(userId)
                .operatorName(userName)
                .remark(dto.getRemark())
                .build();

        ReportLink saved = linkRepo.save(link);
        return Result.success(toVO(saved));
    }

    @Override
    @Transactional
    public Result<Void> removeLink(Long id) {
        if (!linkRepo.existsById(id)) {
            throw new BusinessException("关联绑定记录不存在");
        }
        linkRepo.deleteById(id);
        return Result.success();
    }

    @Override
    public Result<List<ReportLinkVO>> listByReportId(Long reportId) {
        List<ReportLink> list = linkRepo.findByReportId(reportId);
        return Result.success(list.stream().map(this::toVO).toList());
    }

    @Override
    public Result<List<ReportLinkVO>> listByAcceptanceOrderId(Long acceptanceOrderId) {
        List<ReportLink> list = linkRepo.findByAcceptanceOrderId(acceptanceOrderId);
        return Result.success(list.stream().map(this::toVO).toList());
    }

    @Override
    public Result<List<ReportLinkVO>> listBySamplingTaskId(Long samplingTaskId) {
        List<ReportLink> list = linkRepo.findBySamplingTaskId(samplingTaskId);
        return Result.success(list.stream().map(this::toVO).toList());
    }

    @Override
    public Result<PageResult<ReportLinkVO>> page(int page, int size, Long projectId, LinkType linkType, String keyword) {
        Specification<ReportLink> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (projectId != null) {
                predicates.add(cb.equal(root.get("projectId"), projectId));
            }
            if (linkType != null) {
                predicates.add(cb.equal(root.get("linkType"), linkType));
            }
            if (StringUtils.hasText(keyword)) {
                String pattern = "%" + keyword.trim() + "%";
                Predicate p1 = cb.like(root.get("reportNo"), pattern);
                Predicate p2 = cb.like(root.get("materialName"), pattern);
                Predicate p3 = cb.like(root.get("acceptanceOrderNo"), pattern);
                predicates.add(cb.or(p1, p2, p3));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        PageRequest pageRequest = PageRequest.of(Math.max(0, page - 1), size, Sort.by(Sort.Direction.DESC, "id"));
        Page<ReportLink> result = linkRepo.findAll(spec, pageRequest);

        List<ReportLinkVO> voList = result.getContent().stream().map(this::toVO).toList();
        return Result.success(new PageResult<>(result.getTotalElements(), page, size, voList));
    }

    private ReportLinkVO toVO(ReportLink link) {
        ReportLinkVO vo = new ReportLinkVO();
        vo.setId(link.getId());
        vo.setReportId(link.getReportId());
        vo.setReportNo(link.getReportNo());
        vo.setAcceptanceOrderId(link.getAcceptanceOrderId());
        vo.setAcceptanceOrderNo(link.getAcceptanceOrderNo());
        vo.setSamplingTaskId(link.getSamplingTaskId());
        vo.setSamplingTaskNo(link.getSamplingTaskNo());
        vo.setProjectId(link.getProjectId());
        vo.setProjectName(link.getProjectName());
        vo.setMaterialId(link.getMaterialId());
        vo.setMaterialName(link.getMaterialName());
        vo.setLinkType(link.getLinkType());
        vo.setLinkTypeDesc(link.getLinkType() != null ? link.getLinkType().getDescription() : "");
        vo.setOperatorId(link.getOperatorId());
        vo.setOperatorName(link.getOperatorName());
        vo.setRemark(link.getRemark());
        vo.setCreateTime(link.getCreateTime());
        return vo;
    }
}