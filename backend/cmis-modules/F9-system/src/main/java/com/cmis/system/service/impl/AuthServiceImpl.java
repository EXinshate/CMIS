package com.cmis.system.service.impl;

import com.cmis.common.api.ErrorCode;
import com.cmis.common.api.Result;
import com.cmis.common.exception.BusinessException;
import com.cmis.security.jwt.JwtTokenProvider;
import com.cmis.system.dto.ChangePasswordRequest;
import com.cmis.system.dto.LoginRequest;
import com.cmis.system.dto.LoginResponse;
import com.cmis.system.entity.SysRole;
import com.cmis.system.entity.SysUser;
import com.cmis.system.repository.SysUserRepository;
import com.cmis.system.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    @Override
    public Result<LoginResponse> login(LoginRequest req) {
        SysUser user = userRepo.findByUsername(req.getUsername())
                .orElseThrow(() -> new BusinessException(ErrorCode.AUTH_TOKEN_INVALID, "用户不存在或密码错误"));

        if (!Boolean.TRUE.equals(user.getEnabled())) {
            throw new BusinessException(ErrorCode.AUTH_USER_DISABLED);
        }
        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.AUTH_TOKEN_INVALID, "用户不存在或密码错误");
        }

        List<String> roleCodes = user.getRoles().stream().map(SysRole::getCode).toList();
        String token = tokenProvider.generate(user.getId(), user.getUsername(), roleCodes);

        LoginResponse.UserInfo info = new LoginResponse.UserInfo(
                user.getId(), user.getUsername(), user.getRealName(), roleCodes);
        return Result.success(new LoginResponse(token, tokenProvider.getExpirationMs(), info));
    }

    @Override
    @Transactional
    public Result<Void> changePassword(String username, ChangePasswordRequest req) {
        SysUser user = userRepo.findByUsername(username)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        if (!passwordEncoder.matches(req.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        if (req.getNewPassword().length() < 6) {
            throw new BusinessException("新密码长度不能少于 6 位");
        }
        user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        userRepo.save(user);
        return Result.success();
    }
}