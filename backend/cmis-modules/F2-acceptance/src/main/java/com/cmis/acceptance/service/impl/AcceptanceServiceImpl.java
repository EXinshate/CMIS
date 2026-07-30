package com.cmis.acceptance.service.impl;

import com.cmis.acceptance.dto.*;
import com.cmis.acceptance.entity.AcceptanceItem;
import com.cmis.acceptance.entity.AcceptanceOrder;
import com.cmis.acceptance.enums.AcceptanceStatus;
import com.cmis.acceptance.repository.AcceptanceOrderRepository;
import com.cmis.acceptance.service.AcceptanceService;

import com.cmis.basicdata.material.entity.Material;
import com.cmis.basicdata.material.repository.MaterialRepository;
import com.cmis.basicdata.project.entity.Project;
import com.cmis.basicdata.project.repository.ProjectRepository;
import com.cmis.basicdata.supplier.entity.Supplier;
import com.cmis.basicdata.supplier.repository.SupplierRepository;

import com.cmis.common.api.PageResult;
import com.cmis.common.api.Result;
import com.cmis.common.exception.BusinessException;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class AcceptanceServiceImpl implements AcceptanceService {

    private final AcceptanceOrderRepository orderRepo;
    private final ProjectRepository projectRepo;
    private final SupplierRepository supplierRepo;
    private final MaterialRepository materialRepo;

    @Override
    @Transactional
    public Result<AcceptanceOrderVO> create(AcceptanceOrderCreateDTO dto, Long userId, String userName) {
        Project project = projectRepo.findById(dto.getProjectId())
                .orElseThrow(() -> new BusinessException("关联工程项目不存在"));
        Supplier supplier = supplierRepo.findById(dto.getSupplierId())
                .orElseThrow(() -> new BusinessException("关联供应商不存在"));

        AcceptanceOrder order = AcceptanceOrder.builder()
                .orderNo(generateOrderNo())
                .projectId(project.getId())
                .projectName(project.getName())
                .supplierId(supplier.getId())
                .supplierName(supplier.getName())
                .acceptanceDate(dto.getAcceptanceDate())
                .inspectorId(userId)
                .inspectorName(userName)
                .status(AcceptanceStatus.PENDING_AUDIT)
                .remark(dto.getRemark())
                .items(new ArrayList<>())
                .build();

        for (AcceptanceItemDTO itemDTO : dto.getItems()) {
            Material material = materialRepo.findById(itemDTO.getMaterialId())
                    .orElseThrow(() -> new BusinessException("关联材料不存在: ID=" + itemDTO.getMaterialId()));

            AcceptanceItem item = AcceptanceItem.builder()
                    .materialId(material.getId())
                    .materialName(material.getName())
                    .specification(material.getSpec()) // 👈 修正为 getSpec()
                    .unit(material.getUnit())
                    .quantity(itemDTO.getQuantity())
                    .batchNo(itemDTO.getBatchNo())
                    .certificateNo(itemDTO.getCertificateNo())
                    .build();

            order.addItem(item);
        }

        AcceptanceOrder saved = orderRepo.save(order);
        return Result.success(toVO(saved));
    }

    @Override
    @Transactional(readOnly = true)
    public Result<AcceptanceOrderVO> getById(Long id) {
        AcceptanceOrder order = orderRepo.findById(id)
                .orElseThrow(() -> new BusinessException("验收单不存在"));
        return Result.success(toVO(order));
    }

    @Override
    @Transactional(readOnly = true)
    public Result<PageResult<AcceptanceOrderVO>> page(int page, int size, Long projectId, Long supplierId, AcceptanceStatus status) {
        Specification<AcceptanceOrder> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (projectId != null) {
                predicates.add(cb.equal(root.get("projectId"), projectId));
            }
            if (supplierId != null) {
                predicates.add(cb.equal(root.get("supplierId"), supplierId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        PageRequest pageRequest = PageRequest.of(Math.max(0, page - 1), size, Sort.by(Sort.Direction.DESC, "id"));
        Page<AcceptanceOrder> result = orderRepo.findAll(spec, pageRequest);

        List<AcceptanceOrderVO> voList = result.getContent().stream().map(this::toVO).toList();
        return Result.success(new PageResult<>(result.getTotalElements(), page, size, voList));
    }

    @Override
    @Transactional
    public Result<AcceptanceOrderVO> audit(Long id, AcceptanceOrderAuditDTO dto, Long auditorId, String auditorName) {
        AcceptanceOrder order = orderRepo.findById(id)
                .orElseThrow(() -> new BusinessException("验收单不存在"));

        if (order.getStatus() != AcceptanceStatus.PENDING_AUDIT) {
            throw new BusinessException("只有待审核状态的验收单才能审核");
        }

        if (Boolean.TRUE.equals(dto.getPass())) {
            order.setStatus(AcceptanceStatus.PASSED);
        } else {
            order.setStatus(AcceptanceStatus.REJECTED);
        }

        order.setAuditorId(auditorId);
        order.setAuditorName(auditorName);
        order.setAuditOpinion(dto.getAuditOpinion());

        AcceptanceOrder updated = orderRepo.save(order);
        return Result.success(toVO(updated));
    }

    private String generateOrderNo() {
        String prefix = "ACT-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomStr = String.format("%04d", new Random().nextInt(10000));
        return prefix + "-" + randomStr;
    }

    private AcceptanceOrderVO toVO(AcceptanceOrder order) {
        AcceptanceOrderVO vo = new AcceptanceOrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setProjectId(order.getProjectId());
        vo.setProjectName(order.getProjectName());
        vo.setSupplierId(order.getSupplierId());
        vo.setSupplierName(order.getSupplierName());
        vo.setAcceptanceDate(order.getAcceptanceDate());
        vo.setInspectorId(order.getInspectorId());
        vo.setInspectorName(order.getInspectorName());
        vo.setStatus(order.getStatus());
        vo.setStatusDesc(order.getStatus() != null ? order.getStatus().getDescription() : "");
        vo.setAuditorId(order.getAuditorId());
        vo.setAuditorName(order.getAuditorName());
        vo.setAuditOpinion(order.getAuditOpinion());
        vo.setRemark(order.getRemark());
        vo.setCreatedDate(order.getCreateTime()); // 👈 修正为 getCreateTime()

        if (order.getItems() != null) {
            List<AcceptanceItemVO> itemVOs = order.getItems().stream().map(item -> {
                AcceptanceItemVO itemVO = new AcceptanceItemVO();
                itemVO.setId(item.getId());
                itemVO.setMaterialId(item.getMaterialId());
                itemVO.setMaterialName(item.getMaterialName());
                itemVO.setSpecification(item.getSpecification());
                itemVO.setQuantity(item.getQuantity());
                itemVO.setUnit(item.getUnit());
                itemVO.setBatchNo(item.getBatchNo());
                itemVO.setCertificateNo(item.getCertificateNo());
                return itemVO;
            }).toList();
            vo.setItems(itemVOs);
        }
        return vo;
    }
}