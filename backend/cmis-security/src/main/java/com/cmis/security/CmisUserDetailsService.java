package com.cmis.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 占位实现：从 F9-system 接入时会被替换为真实数据库查询。
 * 这里先用内存假数据让 cmis-security 模块能独立编译/启动。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CmisUserDetailsService implements UserDetailsService {

    @Override
    public UserDetails loadUserByUsername(String username) {
        // 临时内存账号，方便 cmis-app 启动后能登录调试。
        // 真实实现会在 F9-system 中通过 SysUserRepository 查询并返回。
        log.warn("[临时] UserDetailsService 使用内存数据，username={}", username);
        Map<String, CmisUserDetails> memory = Map.of(
                "admin", new CmisUserDetails(1L, "admin", "{noop}admin123",
                        true, List.of("ADMIN")),
                "test", new CmisUserDetails(2L, "test", "{noop}test123",
                        true, List.of("USER"))
        );
        CmisUserDetails u = memory.get(username);
        if (u == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }
        return u;
    }
}