package com.cmis.system.service;

import com.cmis.security.CmisUserDetails;
import com.cmis.system.entity.SysRole;
import com.cmis.system.entity.SysUser;
import com.cmis.system.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 真实数据库实现的 UserDetailsService。
 * 注册为 Bean 后，Spring Security 会优先用它，cmis-security 里那段内存实现自动失效。
 */
@Service
@RequiredArgsConstructor
public class CmisUserDetailsServiceImpl implements UserDetailsService {

    private final SysUserRepository userRepo;

    @Override
    public UserDetails loadUserByUsername(String username) {
        SysUser u = userRepo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + username));
        List<String> roles = u.getRoles().stream().map(SysRole::getCode).toList();
        return new CmisUserDetails(
                u.getId(), u.getUsername(), u.getPassword(), u.getEnabled(), roles);
    }
}