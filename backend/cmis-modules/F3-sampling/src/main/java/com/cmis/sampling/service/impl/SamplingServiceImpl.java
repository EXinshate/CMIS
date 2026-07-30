package com.cmis.sampling.service.impl;

import com.cmis.acceptance.entity.AcceptanceItem;
import com.cmis.acceptance.entity.AcceptanceOrder;
import com.cmis.acceptance.enums.AcceptanceStatus;
import com.cmis.acceptance.repository.AcceptanceOrderRepository;

import com.cmis.basicdata.lab.entity.Lab;
import com.cmis.basicdata.lab.repository.LabRepository;
import com.cmis.basicdata.material.entity.Material;
import com.cmis.basicdata.material.repository.MaterialRepository;
import com.cmis.basicdata.project.entity.Project;
import com.cmis.basicdata.project.repository.ProjectRepository;

import com.cmis.common.api.PageResult;
import com.cmis.common.api.Result;
import com.cmis.common.exception.BusinessException;

import com.cmis.sampling.dto.*;
import com.cmis.sampling.entity.SamplingTask;
import com.cmis.sampling.enums.SamplingStatus;
import com.cmis.sampling.repository.SamplingTaskRepository;
import com.cmis.sampling.service.SamplingService;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class SamplingServiceImpl implements SamplingService {

    private final SamplingTaskRepository taskRepo;
    private final AcceptanceOrderRepository acceptanceOrderRepo;
    private final MaterialRepository materialRepo;
    private final ProjectRepository projectRepo;
    private final LabRepository labRepo;

    @Override
    @Transactional
    public Result<List<SamplingTaskVO>> autoGenerateFromAcceptanceOrder(Long acceptanceOrderId) {
        AcceptanceOrder order = acceptanceOrderRepo.findById(acceptanceOrderId)
                .orElseThrow(() -> new BusinessException("验收单不存在"));

        if (order.getStatus() != AcceptanceStatus.PASSED) {
            throw new BusinessException("只有审核通过(PASSED)的进场单才能生成取样任务");
        }

        List<SamplingTask> newTasks = new ArrayList<>();
        if (order.getItems() != null) {
            for (AcceptanceItem item : order.getItems()) {
                // 校验该进场单与该材料是否已经建立过取样任务
                boolean exists = taskRepo.existsByAcceptanceOrderIdAndMaterialId(order.getId(), item.getMaterialId());
                if (!exists) {
                    SamplingTask task = SamplingTask.builder()
                            .taskNo(generateTaskNo())
                            .acceptanceOrderId(order.getId())
                            .acceptanceOrderNo(order.getOrderNo())
                            .projectId(order.getProjectId())
                            .projectName(order.getProjectName())
                            .supplierId(order.getSupplierId())
                            .supplierName(order.getSupplierName())
                            .materialId(item.getMaterialId())
                            .materialName(item.getMaterialName())
                            .specification(item.getSpecification())
                            .batchNo(item.getBatchNo())
                            .representativeQuantity(item.getQuantity())
                            .sampleQuantity("1组") // 默认抽样1组
                            .unit(item.getUnit())
                            .samplingDate(LocalDate.now())
                            .status(SamplingStatus.PENDING_SAMPLE)
                            .remark("由进场单[" + order.getOrderNo() + "]自动触发生成")
                            .build();

                    newTasks.add(taskRepo.save(task));
                }
            }
        }

        List<SamplingTaskVO> voList = newTasks.stream().map(this::toVO).toList();
        return Result.success(voList);
    }

    @Override
    @Transactional
    public Result<SamplingTaskVO> createTask(SamplingTaskCreateDTO dto, Long userId, String userName) {
        AcceptanceOrder order = acceptanceOrderRepo.findById(dto.getAcceptanceOrderId())
                .orElseThrow(() -> new BusinessException("关联进场验收单不存在"));
        Material material = materialRepo.findById(dto.getMaterialId())
                .orElseThrow(() -> new BusinessException("关联材料不存在"));

        SamplingTask task = SamplingTask.builder()
                .taskNo(generateTaskNo())
                .acceptanceOrderId(order.getId())
                .acceptanceOrderNo(order.getOrderNo())
                .projectId(order.getProjectId())
                .projectName(order.getProjectName())
                .supplierId(order.getSupplierId())
                .supplierName(order.getSupplierName())
                .materialId(material.getId())
                .materialName(material.getName())
                .specification(material.getSpec())
                .representativeQuantity(dto.getRepresentativeQuantity())
                .sampleQuantity(dto.getSampleQuantity())
                .unit(material.getUnit())
                .samplerId(userId)
                .samplerName(userName)
                .samplingDate(dto.getSamplingDate())
                .status(SamplingStatus.PENDING_SAMPLE)
                .remark(dto.getRemark())
                .build();

        SamplingTask saved = taskRepo.save(task);
        return Result.success(toVO(saved));
    }

    @Override
    public Result<SamplingTaskVO> getById(Long id) {
        SamplingTask task = taskRepo.findById(id)
                .orElseThrow(() -> new BusinessException("取样任务不存在"));
        return Result.success(toVO(task));
    }

    @Override
    public Result<PageResult<SamplingTaskVO>> page(int page, int size, Long projectId, Long labId, SamplingStatus status, String keyword) {
        Specification<SamplingTask> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (projectId != null) {
                predicates.add(cb.equal(root.get("projectId"), projectId));
            }
            if (labId != null) {
                predicates.add(cb.equal(root.get("labId"), labId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (StringUtils.hasText(keyword)) {
                String pattern = "%" + keyword.trim() + "%";
                Predicate p1 = cb.like(root.get("taskNo"), pattern);
                Predicate p2 = cb.like(root.get("materialName"), pattern);
                Predicate p3 = cb.like(root.get("sealNo"), pattern);
                predicates.add(cb.or(p1, p2, p3));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        PageRequest pageRequest = PageRequest.of(Math.max(0, page - 1), size, Sort.by(Sort.Direction.DESC, "id"));
        Page<SamplingTask> result = taskRepo.findAll(spec, pageRequest);

        List<SamplingTaskVO> voList = result.getContent().stream().map(this::toVO).toList();
        return Result.success(new PageResult<>(result.getTotalElements(), page, size, voList));
    }

    @Override
    @Transactional
    public Result<SamplingTaskVO> sealSample(Long id, SamplingSealDTO dto, Long userId, String userName) {
        SamplingTask task = taskRepo.findById(id)
                .orElseThrow(() -> new BusinessException("取样任务不存在"));

        if (task.getStatus() != SamplingStatus.PENDING_SAMPLE) {
            throw new BusinessException("当前取样任务状态非[待取样]，无法进行封样操作");
        }

        task.setSealNo(dto.getSealNo());
        task.setWitnessName(dto.getWitnessName());
        task.setWitnessUnit(dto.getWitnessUnit());
        task.setSamplerId(userId);
        task.setSamplerName(userName);
        if (dto.getSamplingDate() != null) {
            task.setSamplingDate(dto.getSamplingDate());
        }
        if (StringUtils.hasText(dto.getRemark())) {
            task.setRemark(dto.getRemark());
        }
        task.setStatus(SamplingStatus.SAMPLED);

        SamplingTask updated = taskRepo.save(task);
        return Result.success(toVO(updated));
    }

    @Override
    @Transactional
    public Result<SamplingTaskVO> sendToLab(Long id, SamplingSendDTO dto) {
        SamplingTask task = taskRepo.findById(id)
                .orElseThrow(() -> new BusinessException("取样任务不存在"));

        if (task.getStatus() != SamplingStatus.SAMPLED) {
            throw new BusinessException("必须完成取样/封样(SAMPLED)后才能发送送检");
        }

        Lab lab = labRepo.findById(dto.getLabId())
                .orElseThrow(() -> new BusinessException("指定的检测实验室不存在"));

        task.setLabId(lab.getId());
        task.setLabName(lab.getName());
        if (StringUtils.hasText(dto.getRemark())) {
            task.setRemark(dto.getRemark());
        }
        task.setStatus(SamplingStatus.SENT);

        SamplingTask updated = taskRepo.save(task);
        return Result.success(toVO(updated));
    }

    @Override
    @Transactional
    public Result<SamplingTaskVO> receiveByLab(Long id, Long userId, String userName) {
        SamplingTask task = taskRepo.findById(id)
                .orElseThrow(() -> new BusinessException("取样任务不存在"));

        if (task.getStatus() != SamplingStatus.SENT) {
            throw new BusinessException("只有已发送送检(SENT)状态的样品才能确认接收");
        }

        task.setStatus(SamplingStatus.LAB_RECEIVED);
        SamplingTask updated = taskRepo.save(task);
        return Result.success(toVO(updated));
    }

    private String generateTaskNo() {
        String prefix = "SMP-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomStr = String.format("%04d", new Random().nextInt(10000));
        return prefix + "-" + randomStr;
    }

    private SamplingTaskVO toVO(SamplingTask task) {
        SamplingTaskVO vo = new SamplingTaskVO();
        vo.setId(task.getId());
        vo.setTaskNo(task.getTaskNo());
        vo.setAcceptanceOrderId(task.getAcceptanceOrderId());
        vo.setAcceptanceOrderNo(task.getAcceptanceOrderNo());
        vo.setProjectId(task.getProjectId());
        vo.setProjectName(task.getProjectName());
        vo.setSupplierId(task.getSupplierId());
        vo.setSupplierName(task.getSupplierName());
        vo.setMaterialId(task.getMaterialId());
        vo.setMaterialName(task.getMaterialName());
        vo.setSpecification(task.getSpecification());
        vo.setBatchNo(task.getBatchNo());
        vo.setRepresentativeQuantity(task.getRepresentativeQuantity());
        vo.setSampleQuantity(task.getSampleQuantity());
        vo.setUnit(task.getUnit());
        vo.setSealNo(task.getSealNo());
        vo.setLabId(task.getLabId());
        vo.setLabName(task.getLabName());
        vo.setSamplerId(task.getSamplerId());
        vo.setSamplerName(task.getSamplerName());
        vo.setWitnessName(task.getWitnessName());
        vo.setWitnessUnit(task.getWitnessUnit());
        vo.setSamplingDate(task.getSamplingDate());
        vo.setStatus(task.getStatus());
        vo.setStatusDesc(task.getStatus() != null ? task.getStatus().getDescription() : "");
        vo.setRemark(task.getRemark());
        vo.setCreateTime(task.getCreateTime());
        return vo;
    }
}