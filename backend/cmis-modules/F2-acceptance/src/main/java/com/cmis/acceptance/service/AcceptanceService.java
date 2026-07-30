package com.cmis.acceptance.service;

import com.cmis.acceptance.dto.AcceptanceOrderAuditDTO;
import com.cmis.acceptance.dto.AcceptanceOrderCreateDTO;
import com.cmis.acceptance.dto.AcceptanceOrderVO;
import com.cmis.acceptance.enums.AcceptanceStatus;
import com.cmis.common.api.PageResult;
import com.cmis.common.api.Result;

public interface AcceptanceService {

    Result<AcceptanceOrderVO> create(AcceptanceOrderCreateDTO dto, Long userId, String userName);

    Result<AcceptanceOrderVO> getById(Long id);

    Result<PageResult<AcceptanceOrderVO>> page(int page, int size, Long projectId, Long supplierId, AcceptanceStatus status);

    Result<AcceptanceOrderVO> audit(Long id, AcceptanceOrderAuditDTO dto, Long auditorId, String auditorName);
}