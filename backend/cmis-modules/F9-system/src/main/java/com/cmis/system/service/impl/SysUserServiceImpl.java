package com.cmis.system.service.impl;

import com.cmis.common.api.ErrorCode;
import com.cmis.common.api.PageResult;
import com.cmis.common.api.Result;
import com.cmis.common.exception.BusinessException;
import com.cmis.system.dto.SysUserDTO;
import com.cmis.system.dto.SysUserVO;
import com.cmis.system.entity.SysRole;
import com.cmis.system.entity.SysUser;
import com.cmis.system.repository.SysRoleRepository;
import com.cmis.system.repository.SysUserRepository;
import com.cmis.system.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class SysUserServiceImpl implements SysUserService {

    private final SysUserRepository userRepo;
    private final SysRoleRepository roleRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Result<PageResult<SysUserVO>> page(int page, int size, String keyword) {
        PageRequest pageRequest = PageRequest.of(
            Math.max(page - 1, 0),
            Math.min(Math.max(size, 1), 200),
            Sort.by(Sort.Direction.DESC, "id")
        );

        Page<SysUser> p;
        if (keyword != null && !keyword.isBlank()) {
            // 关键改动：调用 searchByKeyword（@Query 方法）
            p = userRepo.searchByKeyword(keyword.trim(), pageRequest);
        } else {
            p = userRepo.findAll(pageRequest);
        }

        List<SysUserVO> records = p.getContent().stream()
            .map(this::toVO)
            .toList();

        return Result.success(new PageResult<>(p.getTotalElements(), page, size, records));
    }

    @Override
    public Result<SysUserVO> getById(Long id) {
        SysUser u = userRepo.findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.DATA_NOT_FOUND, "用户不存在"));
        return Result.success(toVO(u));
    }

    @Override
    @Transactional
    public Result<SysUserVO> create(SysUserDTO dto) {
        if (dto.getPassword() == null || dto.getPassword().isBlank()) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "密码不能为空");
        }
        SysUser u = new SysUser();
        BeanUtils.copyProperties(dto, u, "password", "id", "deleted");
        u.setPassword(passwordEncoder.encode(dto.getPassword()));
        u.setRoles(toRoles(dto.getRoleIds()));
        return Result.success(toVO(userRepo.save(u)));
    }

    @Override
    @Transactional
    public Result<SysUserVO> update(Long id, SysUserDTO dto) {
        SysUser u = userRepo.findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.DATA_NOT_FOUND, "用户不存在"));
        u.setRealName(dto.getRealName());
        u.setPhone(dto.getPhone());
        u.setEmail(dto.getEmail());
        u.setEnabled(dto.getEnabled() == null ? u.getEnabled() : dto.getEnabled());
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            u.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        if (dto.getRoleIds() != null) {
            u.setRoles(toRoles(dto.getRoleIds()));
        }
        return Result.success(toVO(userRepo.save(u)));
    }

    @Override
    @Transactional
    public Result<Void> delete(Long id) {
        SysUser u = userRepo.findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.DATA_NOT_FOUND, "用户不存在"));
        u.setDeleted(1);
        userRepo.save(u);
        return Result.success();
    }

    private Set<SysRole> toRoles(List<String> roleCodes) {
        if (roleCodes == null || roleCodes.isEmpty()) return new HashSet<>();
        Set<SysRole> out = new HashSet<>();
        for (String code : roleCodes) {
            if (code == null || code.isBlank()) continue;
            SysRole r = roleRepo.findByCodeAndDeletedFalse(code.trim())
                    .orElseThrow(() -> new BusinessException(ErrorCode.PARAM_INVALID, "角色编码不存在: " + code));
            out.add(r);
        }
        return out;
    }

    private SysUserVO toVO(SysUser u) {
        SysUserVO vo = new SysUserVO();
        BeanUtils.copyProperties(u, vo, "password", "deleted", "roles");
        vo.setRoles(u.getRoles().stream().map(SysRole::getCode).toList());
        return vo;
    }
}