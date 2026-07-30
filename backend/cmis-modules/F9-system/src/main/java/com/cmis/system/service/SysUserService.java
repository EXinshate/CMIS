package com.cmis.system.service;

import com.cmis.common.api.PageResult;
import com.cmis.common.api.Result;
import com.cmis.system.dto.SysUserDTO;
import com.cmis.system.dto.SysUserVO;

public interface SysUserService {
    Result<PageResult<SysUserVO>> page(int page, int size, String keyword);
    Result<SysUserVO> getById(Long id);
    Result<SysUserVO> create(SysUserDTO dto);
    Result<SysUserVO> update(Long id, SysUserDTO dto);
    Result<Void> delete(Long id);
}