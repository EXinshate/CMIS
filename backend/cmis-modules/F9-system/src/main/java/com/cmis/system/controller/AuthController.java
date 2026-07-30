package com.cmis.system.controller;

import com.cmis.common.api.Result;
import com.cmis.system.dto.ChangePasswordRequest;
import com.cmis.system.dto.LoginRequest;
import com.cmis.system.dto.LoginResponse;
import com.cmis.system.entity.SysUser;
import com.cmis.system.repository.SysUserRepository;
import com.cmis.system.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth") // 👈 修改为 /api/auth，与 application.yml 中的白名单完全对齐
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final SysUserRepository userRepo;

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    /** 当前登录用户信息 */
    @GetMapping("/me")
    public Result<LoginResponse.UserInfo> me(@AuthenticationPrincipal Object principal) {
        if (principal == null) {
            return Result.fail(401, "未登录");
        }
        String username = principal.toString();
        SysUser u = userRepo.findByUsername(username).orElse(null);
        if (u == null) {
            return Result.fail(404, "用户不存在");
        }
        List<String> roles = u.getRoles().stream()
                .map(r -> r.getCode().replace("ROLE_", "")).toList();
        return Result.success(new LoginResponse.UserInfo(u.getId(), u.getUsername(), u.getRealName(), roles));
    }

    /** 修改密码 */
    @PostMapping("/change-password")
    public Result<Void> changePassword(@AuthenticationPrincipal Object principal,
                                       @Valid @RequestBody ChangePasswordRequest req) {
        if (principal == null) {
            return Result.fail(401, "未登录");
        }
        return authService.changePassword(principal.toString(), req);
    }
}